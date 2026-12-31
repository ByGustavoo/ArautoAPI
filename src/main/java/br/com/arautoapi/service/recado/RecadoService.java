package br.com.arautoapi.service.recado;

import br.com.arautoapi.enums.TipoAcao;
import br.com.arautoapi.exceptions.RecadoNaoEncontradoException;
import br.com.arautoapi.model.dto.acao.AcaoDTO;
import br.com.arautoapi.model.dto.recado.LeituraRecadosRequest;
import br.com.arautoapi.model.dto.recado.RecadoRequest;
import br.com.arautoapi.model.dto.recado.RecadoResolvidoResponse;
import br.com.arautoapi.model.dto.recado.RecadoResponse;
import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import br.com.arautoapi.model.entity.autoria.Autoria;
import br.com.arautoapi.model.entity.recado.Recado;
import br.com.arautoapi.model.entity.usuario.Usuario;
import br.com.arautoapi.model.mapper.recado.RecadoMapper;
import br.com.arautoapi.repository.recado.LeituraDeRecadoRepository;
import br.com.arautoapi.repository.recado.RecadoRepository;
import br.com.arautoapi.service.acao.AcaoService;
import br.com.arautoapi.service.usuario.PermissaoService;
import br.com.arautoapi.util.DataUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecadoService {

    private final AcaoService acaoService;
    private final RecadoMapper recadoMapper;
    private final PermissaoService permissaoService;
    private final RecadoRepository recadoRepository;
    private final LeituraDeRecadoRepository leituraDeRecadoRepository;

    @Transactional(readOnly = true)
    public List<RecadoResponse> listarEmAberto(UsuarioDTO usuarioLogado) {
        var recados = recadoRepository.findByResolucaoEmIsNullOrderByDataCriacaoDesc();
        var lidos = leituraDeRecadoRepository.buscarIdsLidos(usuarioLogado.id(), recados);

        return recados.stream()
                .map(recado -> recadoMapper.toResponse(recado, lidos.contains(recado.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RecadoResolvidoResponse> listarResolvidos(UsuarioDTO usuarioLogado) {
        var inicio = DataUtil.inicioDoDia(DataUtil.hoje().minusDays(7));
        var recados = recadoRepository.findByResolucaoEmGreaterThanEqualOrderByResolucaoEmDesc(inicio);
        var lidos = leituraDeRecadoRepository.buscarIdsLidos(usuarioLogado.id(), recados);

        return recados.stream()
                .map(recado -> recadoMapper.toResolvidoResponse(recado, lidos.contains(recado.getId())))
                .toList();
    }

    @Transactional
    public RecadoResponse salvar(RecadoRequest recadoRequest, UsuarioDTO usuarioLogado) {
        log.info("Salvando o recado... - Categoria: {} - Usuário: [{}]", recadoRequest.categoria(), usuarioLogado.id());
        var autor = permissaoService.buscarUsuario(usuarioLogado);
        var recado = recadoRepository.saveAndFlush(recadoMapper.toEntity(recadoRequest, autor));

        leituraDeRecadoRepository.salvarQueFaltam(autor.getId(), Set.of(recado.getId()));
        acaoService.salvar(AcaoDTO.sobreRecadoNovo(), autor);
        log.info("Recado salvo! - ID: [{}]", recado.getId());

        return recadoMapper.toResponse(recado, true);
    }

    @Transactional
    public void marcarComoLidos(LeituraRecadosRequest leituraRecadosRequest, UsuarioDTO usuarioLogado) {
        log.info("Marcando os recados como lidos... - Quantidade: {} - Usuário: [{}]", leituraRecadosRequest.idsDosRecados().size(), usuarioLogado.id());
        var ids = Set.copyOf(leituraRecadosRequest.idsDosRecados());
        if (recadoRepository.countByIdIn(ids) < ids.size()) throw montarNaoEncontrado();

        leituraDeRecadoRepository.salvarQueFaltam(usuarioLogado.id(), ids);
    }

    @Transactional
    public RecadoResolvidoResponse resolver(UUID id, UsuarioDTO usuarioLogado) {
        log.info("Resolvendo o recado... - ID: [{}] - Usuário: [{}]", id, usuarioLogado.id());
        var autor = permissaoService.buscarUsuario(usuarioLogado);
        var recado = buscarTravando(id);

        if (recado.getResolucao() == null) {
            recado.setResolucao(new Autoria(autor, OffsetDateTime.now()));
            registrar("Resolveu o recado de", recado, autor);
        }

        var lidos = leituraDeRecadoRepository.buscarIdsLidos(autor.getId(), List.of(recado));
        return recadoMapper.toResolvidoResponse(recado, lidos.contains(id));
    }

    @Transactional
    public void reabrir(UUID id, UsuarioDTO usuarioLogado) {
        log.info("Reabrindo o recado... - ID: [{}] - Usuário: [{}]", id, usuarioLogado.id());
        var autor = permissaoService.buscarUsuario(usuarioLogado);
        var recado = buscarTravando(id);
        if (recado.getResolucao() == null) return;

        recado.setResolucao(null);
        registrar("Reabriu o recado de", recado, autor);
    }

    private Recado buscarTravando(UUID id) {
        return recadoRepository.buscarTravando(id).orElseThrow(this::montarNaoEncontrado);
    }

    private RecadoNaoEncontradoException montarNaoEncontrado() {
        log.error("O recado não existe mais!");
        return new RecadoNaoEncontradoException("O recado não existe mais!");
    }

    private void registrar(String descricao, Recado recado, Usuario autor) {
        acaoService.salvar(AcaoDTO.sobrePessoa(TipoAcao.TURNO, descricao, recado.getAutor().getNome()), autor);
    }
}