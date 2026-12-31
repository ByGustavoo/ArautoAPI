package br.com.arautoapi.service.unidade;

import br.com.arautoapi.enums.TipoAcao;
import br.com.arautoapi.exceptions.RamalRepetidoException;
import br.com.arautoapi.exceptions.UnidadeComHistoricoException;
import br.com.arautoapi.exceptions.UnidadeNaoEncontradaException;
import br.com.arautoapi.exceptions.UnidadeRepetidaException;
import br.com.arautoapi.model.dto.acao.AcaoDTO;
import br.com.arautoapi.model.dto.unidade.AtualizarUnidadeRequest;
import br.com.arautoapi.model.dto.unidade.EnderecoUnidadeRequest;
import br.com.arautoapi.model.dto.unidade.TitularRequest;
import br.com.arautoapi.model.dto.unidade.TotalDaUnidadeDTO;
import br.com.arautoapi.model.dto.unidade.UnidadeDaListaResponse;
import br.com.arautoapi.model.dto.unidade.UnidadeRequest;
import br.com.arautoapi.model.dto.unidade.UnidadeResponse;
import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import br.com.arautoapi.model.entity.unidade.Morador;
import br.com.arautoapi.model.entity.unidade.Unidade;
import br.com.arautoapi.model.entity.unidade.Veiculo;
import br.com.arautoapi.model.entity.usuario.Usuario;
import br.com.arautoapi.model.mapper.unidade.EnderecoUnidadeMapper;
import br.com.arautoapi.model.mapper.unidade.MoradorMapper;
import br.com.arautoapi.model.mapper.unidade.UnidadeMapper;
import br.com.arautoapi.repository.encomenda.EncomendaRepository;
import br.com.arautoapi.repository.unidade.MoradorRepository;
import br.com.arautoapi.repository.unidade.UnidadeRepository;
import br.com.arautoapi.repository.unidade.VeiculoRepository;
import br.com.arautoapi.service.acao.AcaoService;
import br.com.arautoapi.service.usuario.PermissaoService;
import br.com.arautoapi.util.EnderecoUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UnidadeService {

    private final AcaoService acaoService;
    private final UnidadeMapper unidadeMapper;
    private final MoradorMapper moradorMapper;
    private final PermissaoService permissaoService;
    private final UnidadeRepository unidadeRepository;
    private final MoradorRepository moradorRepository;
    private final VeiculoRepository veiculoRepository;
    private final EncomendaRepository encomendaRepository;
    private final EnderecoUnidadeMapper enderecoUnidadeMapper;
    private final VinculoUnidadeService vinculoUnidadeService;

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public List<UnidadeDaListaResponse> listar() {
        log.info("Listando as unidades...");
        var pendentes = encomendaRepository.contarPendentesPorUnidade()
                .stream()
                .collect(Collectors.toMap(TotalDaUnidadeDTO::idUnidade, TotalDaUnidadeDTO::total));

        return detalharTodas()
                .entrySet()
                .stream()
                .map(unidade -> unidadeMapper.toUnidadeDaListaResponse(
                        unidade.getValue(),
                        pendentes.getOrDefault(unidade.getKey().getId(), 0L).intValue()))
                .toList();
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Map<Unidade, UnidadeResponse> detalharTodas() {
        var moradores = agrupar(moradorRepository.findAllByOrderByTitularDescOrdem(), Morador::getUnidade);
        var veiculos = agrupar(veiculoRepository.findAllByOrderByOrdem(), Veiculo::getUnidade);
        var unidades = new LinkedHashMap<Unidade, UnidadeResponse>();

        unidadeRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(Unidade::getEndereco, EnderecoUtil.ORDEM))
                .forEach(unidade -> unidades.put(unidade, unidadeMapper.toResponse(
                        unidade,
                        moradores.getOrDefault(unidade.getId(), List.of()),
                        veiculos.getOrDefault(unidade.getId(), List.of()))));

        return unidades;
    }

    @Transactional(readOnly = true)
    public Unidade buscar(String chave) {
        return unidadeRepository.findByChave(chave)
                .orElseThrow(() -> {
                    log.error("A unidade não existe mais! - Chave: {}", chave);
                    return new UnidadeNaoEncontradaException("A unidade não existe mais!");
                });
    }

    @Transactional(readOnly = true)
    public Unidade buscar(EnderecoUnidadeRequest enderecoUnidadeRequest) {
        return buscar(EnderecoUtil.montarChave(enderecoUnidadeMapper.toEntity(enderecoUnidadeRequest)));
    }

    @Transactional(readOnly = true)
    public UnidadeResponse detalhar(Unidade unidade) {
        return unidadeMapper.toResponse(
                unidade,
                moradorRepository.findByUnidadeOrderByTitularDescOrdem(unidade),
                veiculoRepository.findByUnidadeOrderByOrdem(unidade));
    }

    @Transactional
    public UnidadeResponse salvar(UnidadeRequest unidadeRequest, UsuarioDTO usuarioLogado) {
        log.info("Salvando a unidade... - Usuário: [{}]", usuarioLogado.id());
        var autor = travarParaMudar(usuarioLogado);
        var chave = EnderecoUtil.montarChave(enderecoUnidadeMapper.toEntity(unidadeRequest.unidade()));
        if (unidadeRepository.existsByChave(chave)) {
            log.error("A unidade já existe!");
            throw new UnidadeRepetidaException("A unidade já existe!");
        }
        validarRamalLivre(unidadeRequest.ramal(), chave);

        var unidade = unidadeRepository.save(unidadeMapper.toEntity(unidadeRequest, chave));
        salvarTitular(unidadeRequest.titular(), unidade);
        registrar("Cadastrou a unidade", unidade, autor);
        log.info("Unidade salva! - Unidade: {}", unidade.getChave());

        return detalhar(unidade);
    }

    @Transactional
    public UnidadeResponse atualizar(String chave, AtualizarUnidadeRequest atualizarUnidadeRequest, UsuarioDTO usuarioLogado) {
        log.info("Atualizando a unidade... - Unidade: {} - Usuário: [{}]", chave, usuarioLogado.id());
        var autor = travarParaMudar(usuarioLogado);
        var unidade = buscar(chave);
        validarRamalLivre(atualizarUnidadeRequest.ramal(), chave);

        unidadeMapper.atualizar(atualizarUnidadeRequest, unidade);
        registrar("Editou a unidade", unidade, autor);

        return detalhar(unidade);
    }

    @Transactional
    public void deletar(String chave, UsuarioDTO usuarioLogado) {
        log.info("Deletando a unidade... - Unidade: {} - Usuário: [{}]", chave, usuarioLogado.id());
        var autor = travarParaMudar(usuarioLogado);
        var unidade = buscar(chave);
        if (!vinculoUnidadeService.podeExcluir(unidade)) {
            log.error("A unidade tem moradores, veículos ou histórico!");
            throw new UnidadeComHistoricoException("A unidade tem moradores, veículos ou histórico!");
        }

        unidadeRepository.delete(unidade);
        registrar("Excluiu a unidade", unidade, autor);
    }

    @Transactional
    public Usuario travarParaMudar(UsuarioDTO usuarioLogado) {
        unidadeRepository.travar();
        return permissaoService.buscarSindico(usuarioLogado);
    }

    private <T> Map<UUID, List<T>> agrupar(List<T> itens, Function<T, Unidade> unidadeDoItem) {
        return itens.stream().collect(Collectors.groupingBy(item -> unidadeDoItem.apply(item).getId()));
    }

    private void validarRamalLivre(String ramal, String chave) {
        var repetido = unidadeRepository.findByRamal(ramal).filter(dona -> !dona.getChave().equals(chave));

        if (repetido.isPresent()) {
            log.error("O ramal já é de outra unidade!");
            throw new RamalRepetidoException("O ramal já é de outra unidade!");
        }
    }

    private void salvarTitular(TitularRequest titularRequest, Unidade unidade) {
        if (titularRequest == null) return;

        moradorRepository.save(moradorMapper.toEntity(moradorMapper.toRequest(titularRequest, true), unidade));
    }

    private void registrar(String descricao, Unidade unidade, Usuario autor) {
        acaoService.salvar(AcaoDTO.sobreUnidade(TipoAcao.CADASTRO, descricao, unidade.getEndereco()), autor);
    }
}