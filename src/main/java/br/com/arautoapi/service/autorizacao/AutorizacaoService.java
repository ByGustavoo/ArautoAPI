package br.com.arautoapi.service.autorizacao;

import br.com.arautoapi.exceptions.AutorizacaoNaoEncontradaException;
import br.com.arautoapi.exceptions.AutorizacaoVencidaException;
import br.com.arautoapi.model.dto.acao.AcaoDTO;
import br.com.arautoapi.model.dto.autorizacao.AutorizacaoRequest;
import br.com.arautoapi.model.dto.autorizacao.AutorizacaoResponse;
import br.com.arautoapi.model.dto.entrada.UltimaEntradaDTO;
import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import br.com.arautoapi.model.entity.autoria.Autoria;
import br.com.arautoapi.model.entity.autorizacao.Autorizacao;
import br.com.arautoapi.model.entity.unidade.Unidade;
import br.com.arautoapi.model.mapper.autorizacao.AutorizacaoMapper;
import br.com.arautoapi.repository.autorizacao.AutorizacaoRepository;
import br.com.arautoapi.repository.entrada.EntradaRepository;
import br.com.arautoapi.service.acao.AcaoService;
import br.com.arautoapi.service.bloqueio.BloqueioService;
import br.com.arautoapi.service.unidade.UnidadeService;
import br.com.arautoapi.service.usuario.PermissaoService;
import br.com.arautoapi.util.DataUtil;
import br.com.arautoapi.util.ValidadeUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AutorizacaoService {

    private final AcaoService acaoService;
    private final UnidadeService unidadeService;
    private final BloqueioService bloqueioService;
    private final PermissaoService permissaoService;
    private final AutorizacaoMapper autorizacaoMapper;
    private final EntradaRepository entradaRepository;
    private final AutorizacaoRepository autorizacaoRepository;
    private final CancelamentoAutorizacaoService cancelamentoAutorizacaoService;

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public List<AutorizacaoResponse> listar() {
        log.info("Listando as autorizações...");
        return listar(autorizacao -> true);
    }

    @Transactional(readOnly = true)
    public List<AutorizacaoResponse> listarDeHoje() {
        return listar(this::valeHoje);
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public List<AutorizacaoResponse> listarEsperados() {
        log.info("Listando quem é esperado hoje...");
        return listarDeHoje()
                .stream()
                .filter(autorizacao -> autorizacao.entrouEm() == null)
                .toList();
    }

    @Transactional(readOnly = true)
    public Autorizacao buscarQueValeHoje(UUID id, Unidade unidade) {
        return autorizacaoRepository.findByIdAndCancelamentoEmIsNull(id)
                .filter(this::valeHoje)
                .filter(autorizacao -> autorizacao.getUnidade().getId().equals(unidade.getId()))
                .orElseThrow(() -> {
                    log.error("A autorização não vale mais! - ID: [{}]", id);
                    return new AutorizacaoVencidaException("A autorização não vale mais!");
                });
    }

    @Transactional
    public AutorizacaoResponse salvar(AutorizacaoRequest autorizacaoRequest, UsuarioDTO usuarioLogado) {
        log.info("Salvando a autorização... - Usuário: [{}]", usuarioLogado.id());
        bloqueioService.travar();
        var autor = permissaoService.buscarUsuario(usuarioLogado);
        var unidade = unidadeService.buscar(autorizacaoRequest.unidade());
        bloqueioService.validarPlacaLivre(autorizacaoRequest.placa());

        var autorizacao = autorizacaoRepository.saveAndFlush(autorizacaoMapper.toEntity(autorizacaoRequest, unidade, autor));
        acaoService.salvar(AcaoDTO.sobreAutorizacao("Autorizou", autorizacao), autor);
        log.info("Autorização salva! - ID: [{}]", autorizacao.getId());

        return autorizacaoMapper.toResponse(autorizacao, null);
    }

    @Transactional
    public AutorizacaoResponse atualizar(UUID id, AutorizacaoRequest autorizacaoRequest, UsuarioDTO usuarioLogado) {
        log.info("Atualizando a autorização... - ID: [{}] - Usuário: [{}]", id, usuarioLogado.id());
        bloqueioService.travar();
        var autor = permissaoService.buscarUsuario(usuarioLogado);
        var autorizacao = buscar(id);
        var unidade = unidadeService.buscar(autorizacaoRequest.unidade());
        bloqueioService.validarPlacaLivre(autorizacaoRequest.placa());

        acaoService.salvar(AcaoDTO.sobreAutorizacao("Editou a autorização de", autorizacao), autor);
        autorizacaoMapper.atualizar(autorizacaoRequest, unidade, new Autoria(autor, OffsetDateTime.now()), autorizacao);

        return autorizacaoMapper.toResponse(autorizacao, buscarEntradasDeHoje().get(id));
    }

    @Transactional
    public void deletar(UUID id, UsuarioDTO usuarioLogado) {
        log.info("Cancelando a autorização... - ID: [{}] - Usuário: [{}]", id, usuarioLogado.id());
        bloqueioService.travar();
        cancelamentoAutorizacaoService.cancelar(buscar(id), permissaoService.buscarUsuario(usuarioLogado));
    }

    private List<AutorizacaoResponse> listar(Predicate<Autorizacao> condicao) {
        var entradas = buscarEntradasDeHoje();

        return autorizacaoRepository.buscarNaoTerminadas(DataUtil.hoje())
                .stream()
                .filter(condicao)
                .map(autorizacao -> autorizacaoMapper.toResponse(autorizacao, entradas.get(autorizacao.getId())))
                .toList();
    }

    private boolean valeHoje(Autorizacao autorizacao) {
        return ValidadeUtil.valeEm(autorizacao.getValidade(), DataUtil.hoje());
    }

    private Autorizacao buscar(UUID id) {
        return autorizacaoRepository.findByIdAndCancelamentoEmIsNull(id)
                .orElseThrow(() -> {
                    log.error("A autorização não existe mais! - ID: [{}]", id);
                    return new AutorizacaoNaoEncontradaException("A autorização não existe mais!");
                });
    }

    private Map<UUID, OffsetDateTime> buscarEntradasDeHoje() {
        return entradaRepository.buscarUltimasPorAutorizacao(DataUtil.inicioDoDia(DataUtil.hoje()))
                .stream()
                .collect(Collectors.toMap(UltimaEntradaDTO::id, UltimaEntradaDTO::dataHora));
    }
}