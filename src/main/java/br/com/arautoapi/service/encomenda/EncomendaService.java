package br.com.arautoapi.service.encomenda;

import br.com.arautoapi.exceptions.EncomendaJaRetiradaException;
import br.com.arautoapi.exceptions.EncomendaNaoEncontradaException;
import br.com.arautoapi.model.dto.acao.AcaoDTO;
import br.com.arautoapi.model.dto.encomenda.EncomendaPendenteResponse;
import br.com.arautoapi.model.dto.encomenda.EncomendaRequest;
import br.com.arautoapi.model.dto.encomenda.EncomendaResponse;
import br.com.arautoapi.model.dto.encomenda.EncomendasResponse;
import br.com.arautoapi.model.dto.encomenda.RetiradaRequest;
import br.com.arautoapi.model.dto.encomenda.RetiradaResponse;
import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import br.com.arautoapi.model.entity.autoria.Autoria;
import br.com.arautoapi.model.entity.encomenda.Encomenda;
import br.com.arautoapi.model.entity.unidade.Unidade;
import br.com.arautoapi.model.mapper.encomenda.EncomendaMapper;
import br.com.arautoapi.repository.encomenda.EncomendaRepository;
import br.com.arautoapi.service.acao.AcaoService;
import br.com.arautoapi.service.unidade.UnidadeService;
import br.com.arautoapi.service.usuario.PermissaoService;
import br.com.arautoapi.util.DataUtil;
import br.com.arautoapi.util.TextoUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

@Slf4j
@Service
@RequiredArgsConstructor
public class EncomendaService {

    private final AcaoService acaoService;
    private final UnidadeService unidadeService;
    private final EncomendaMapper encomendaMapper;
    private final PermissaoService permissaoService;
    private final EncomendaRepository encomendaRepository;

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public EncomendasResponse listar() {
        log.info("Listando as encomendas...");
        var retiradas = encomendaRepository.findByRetiradaEmGreaterThanEqualOrderByRetiradaEmDesc(DataUtil.inicioDoDia(DataUtil.hoje().minusDays(29)))
                .stream()
                .map(this::montarRetirada)
                .toList();

        return new EncomendasResponse(listarPendentes(), retiradas);
    }

    @Transactional(readOnly = true)
    public List<EncomendaPendenteResponse> listarPendentes() {
        return encomendaRepository.findByRetiradaEmIsNullOrderByDataCriacao()
                .stream()
                .map(this::montarPendente)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EncomendaPendenteResponse> listarPendentes(Unidade unidade) {
        return encomendaRepository.findByUnidadeAndRetiradaEmIsNullOrderByDataCriacao(unidade)
                .stream()
                .map(this::montarPendente)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RetiradaResponse> listarRetiradas(Unidade unidade) {
        return encomendaRepository.findByUnidadeAndRetiradaEmIsNotNullOrderByRetiradaEmDesc(unidade)
                .stream()
                .map(this::montarRetirada)
                .toList();
    }

    @Transactional
    public EncomendaResponse salvar(EncomendaRequest encomendaRequest, UsuarioDTO usuarioLogado) {
        log.info("Salvando a encomenda... - Volumes: {} - Usuário: [{}]", encomendaRequest.volumes(), usuarioLogado.id());
        var autor = permissaoService.buscarUsuario(usuarioLogado);
        var unidade = unidadeService.buscar(encomendaRequest.unidade());

        var encomenda = encomendaRepository.saveAndFlush(encomendaMapper.toEntity(encomendaRequest, unidade, autor));
        acaoService.salvar(AcaoDTO.sobreChegada("Registrou " + descreverVolumes(encomenda) + " para", encomenda), autor);
        log.info("Encomenda salva! - ID: [{}]", encomenda.getId());

        return encomendaMapper.toResponse(encomenda);
    }

    @Transactional
    public RetiradaResponse retirar(UUID id, RetiradaRequest retiradaRequest, UsuarioDTO usuarioLogado) {
        log.info("Salvando a retirada da encomenda... - ID: [{}] - Usuário: [{}]", id, usuarioLogado.id());
        var autor = permissaoService.buscarUsuario(usuarioLogado);
        var encomenda = encomendaRepository.buscarTravando(id)
                .orElseThrow(() -> {
                    log.error("A encomenda não existe! - ID: [{}]", id);
                    return new EncomendaNaoEncontradaException("A encomenda não existe!");
                });
        if (encomenda.getRetiradaEm() != null) {
            log.error("A encomenda não está mais pendente!");
            throw new EncomendaJaRetiradaException("A encomenda não está mais pendente!");
        }

        encomendaMapper.retirar(retiradaRequest, new Autoria(autor, OffsetDateTime.now()), encomenda);
        acaoService.salvar(AcaoDTO.sobreRetirada("Entregou " + descreverVolumes(encomenda) + " a", encomenda), autor);

        return montarRetirada(encomenda);
    }

    private String descreverVolumes(Encomenda encomenda) {
        var descricao = encomenda.getDescricao() == null ? "" : encomenda.getDescricao().strip();
        var tipo = Stream.of("caixa", "pacote", "envelope", "sacola")
                .filter(nome -> List.of(nome, nome + "s").contains(TextoUtil.normalizar(descricao)))
                .findFirst();
        var contagem = encomenda.getVolumes() + " " + tipo.orElse("pacote") + (encomenda.getVolumes() == 1 ? "" : "s");

        return descricao.isEmpty() || tipo.isPresent() ? contagem : contagem + " (" + descricao + ")";
    }

    private EncomendaPendenteResponse montarPendente(Encomenda encomenda) {
        return encomendaMapper.toPendenteResponse(encomenda, DataUtil.diasEntre(encomenda.getDataCriacao(), OffsetDateTime.now()));
    }

    private RetiradaResponse montarRetirada(Encomenda encomenda) {
        return encomendaMapper.toRetiradaResponse(encomenda, DataUtil.diasEntre(encomenda.getDataCriacao(), encomenda.getRetiradaEm()));
    }
}