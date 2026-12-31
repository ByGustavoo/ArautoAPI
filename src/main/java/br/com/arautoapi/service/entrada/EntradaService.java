package br.com.arautoapi.service.entrada;

import br.com.arautoapi.enums.PerfilUsuario;
import br.com.arautoapi.enums.SituacaoDaEntrada;
import br.com.arautoapi.exceptions.EntradaBloqueadaException;
import br.com.arautoapi.exceptions.EntradaNaoEncontradaException;
import br.com.arautoapi.exceptions.EntradaNaoRegistradaException;
import br.com.arautoapi.exceptions.PermissaoNegadaException;
import br.com.arautoapi.exceptions.PrazoDeAnulacaoEncerradoException;
import br.com.arautoapi.model.dto.acao.AcaoDTO;
import br.com.arautoapi.model.dto.consulta.VisitaResponse;
import br.com.arautoapi.model.dto.entrada.EntradaNegadaRequest;
import br.com.arautoapi.model.dto.entrada.EntradaRequest;
import br.com.arautoapi.model.dto.entrada.EntradaResponse;
import br.com.arautoapi.model.dto.entrada.EntradasDoDiaResponse;
import br.com.arautoapi.model.dto.entrada.RegistroDeEntradaResponse;
import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import br.com.arautoapi.model.entity.autoria.Autoria;
import br.com.arautoapi.model.entity.autorizacao.Autorizacao;
import br.com.arautoapi.model.entity.entrada.Entrada;
import br.com.arautoapi.model.entity.unidade.Unidade;
import br.com.arautoapi.model.entity.usuario.Usuario;
import br.com.arautoapi.model.mapper.entrada.EntradaMapper;
import br.com.arautoapi.repository.entrada.EntradaRepository;
import br.com.arautoapi.service.acao.AcaoService;
import br.com.arautoapi.service.autorizacao.AutorizacaoService;
import br.com.arautoapi.service.bloqueio.BloqueioService;
import br.com.arautoapi.service.pessoa.PessoaService;
import br.com.arautoapi.service.unidade.UnidadeService;
import br.com.arautoapi.service.usuario.PermissaoService;
import br.com.arautoapi.util.DataUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class EntradaService {

    private final AcaoService acaoService;
    private final EntradaMapper entradaMapper;
    private final PessoaService pessoaService;
    private final UnidadeService unidadeService;
    private final BloqueioService bloqueioService;
    private final PermissaoService permissaoService;
    private final EntradaRepository entradaRepository;
    private final AutorizacaoService autorizacaoService;

    @Transactional(readOnly = true)
    public List<RegistroDeEntradaResponse> listarDaUnidade(Unidade unidade) {
        return entradaRepository.findByUnidadeOrderByDataCriacaoDesc(unidade)
                .stream()
                .map(entradaMapper::toRegistroResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EntradaResponse> listarDeHoje() {
        return buscarNoDia(DataUtil.hoje())
                .stream()
                .filter(entrada -> entrada.getSituacao() == SituacaoDaEntrada.REGISTRADA)
                .map(entradaMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public EntradasDoDiaResponse buscarDoDia(LocalDate dia) {
        log.info("Buscando as entradas... - Dia: {}", dia);
        var entradas = buscarNoDia(dia).stream().map(entradaMapper::toRegistroResponse).toList();

        return new EntradasDoDiaResponse(dia, DataUtil.hoje().minusDays(29), entradas);
    }

    @Transactional
    public VisitaResponse salvar(EntradaRequest entradaRequest, UsuarioDTO usuarioLogado) {
        log.info("Salvando a entrada... - Tipo: {} - Usuário: [{}]", entradaRequest.tipo(), usuarioLogado.id());
        bloqueioService.travar();
        var porteiro = permissaoService.buscarUsuario(usuarioLogado);
        validarPlacaLivre(entradaRequest.placa());
        var unidade = unidadeService.buscar(entradaRequest.unidade());
        var autorizacao = buscarAutorizacao(entradaRequest.idAutorizacao(), unidade);

        var entrada = entradaRepository.saveAndFlush(entradaMapper.toEntity(entradaRequest, unidade, autorizacao, porteiro));
        pessoaService.guardar(entrada, entradaRequest.documento());
        acaoService.salvar(AcaoDTO.sobreEntrada("Registrou a entrada de", entrada), porteiro);
        log.info("Entrada salva! - ID: [{}]", entrada.getId());

        return entradaMapper.toVisitaResponse(entrada);
    }

    @Transactional
    public VisitaResponse salvarNegada(EntradaNegadaRequest entradaNegadaRequest, UsuarioDTO usuarioLogado) {
        log.info("Salvando a entrada negada... - Tipo: {} - Usuário: [{}]", entradaNegadaRequest.tipo(), usuarioLogado.id());
        bloqueioService.travar();
        var porteiro = permissaoService.buscarUsuario(usuarioLogado);
        var unidade = entradaNegadaRequest.unidade() == null ? null : unidadeService.buscar(entradaNegadaRequest.unidade());

        var entrada = entradaRepository.saveAndFlush(entradaMapper.toEntity(entradaNegadaRequest, unidade, porteiro));
        pessoaService.guardar(entrada, entradaNegadaRequest.documento());
        acaoService.salvar(AcaoDTO.sobreEntrada("Negou a entrada de", entrada), porteiro);
        log.info("Entrada negada salva! - ID: [{}]", entrada.getId());

        return entradaMapper.toVisitaResponse(entrada);
    }

    @Transactional
    public RegistroDeEntradaResponse anular(UUID id, UsuarioDTO usuarioLogado) {
        log.info("Anulando a entrada... - ID: [{}] - Usuário: [{}]", id, usuarioLogado.id());
        bloqueioService.travar();
        var autor = permissaoService.buscarUsuario(usuarioLogado);
        var entrada = entradaRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("A entrada não existe! - ID: [{}]", id);
                    return new EntradaNaoEncontradaException("A entrada não existe!");
                });
        validarAnulacao(entrada, autor);

        entradaMapper.anular(new Autoria(autor, OffsetDateTime.now()), entrada);
        acaoService.salvar(AcaoDTO.sobreEntrada("Anulou a entrada de", entrada), autor);

        return entradaMapper.toRegistroResponse(entrada);
    }

    private List<Entrada> buscarNoDia(LocalDate dia) {
        return entradaRepository.buscarNoPeriodo(DataUtil.inicioDoDia(dia), DataUtil.inicioDoDia(dia.plusDays(1)));
    }

    private void validarPlacaLivre(String placa) {
        bloqueioService.buscarDaPlaca(placa).ifPresent(bloqueio -> {
            log.error("A entrada está bloqueada!");
            throw new EntradaBloqueadaException("A entrada está bloqueada!", bloqueio);
        });
    }

    private Autorizacao buscarAutorizacao(UUID idAutorizacao, Unidade unidade) {
        return idAutorizacao == null ? null : autorizacaoService.buscarQueValeHoje(idAutorizacao, unidade);
    }

    private void validarAnulacao(Entrada entrada, Usuario autor) {
        var ehSindico = autor.getPerfil() == PerfilUsuario.SINDICO;

        if (!ehSindico && !entrada.getPorteiro().getId().equals(autor.getId())) {
            log.error("Só quem registrou ou o síndico pode anular esta entrada!");
            throw new PermissaoNegadaException("Só quem registrou ou o síndico pode anular esta entrada!");
        }

        if (entrada.getSituacao() != SituacaoDaEntrada.REGISTRADA) {
            log.error("Só uma entrada registrada pode ser anulada!");
            throw new EntradaNaoRegistradaException("Só uma entrada registrada pode ser anulada!");
        }

        if (!ehSindico && !entrada.getDataCriacao().plusMinutes(10).isAfter(OffsetDateTime.now())) {
            log.error("O prazo de 10 minutos para anular acabou. Agora, só o síndico!");
            throw new PrazoDeAnulacaoEncerradoException("O prazo de 10 minutos para anular acabou. Agora, só o síndico!");
        }
    }
}