package br.com.arautoapi.service.unidade;

import br.com.arautoapi.exceptions.PlacaRepetidaException;
import br.com.arautoapi.exceptions.VeiculoNaoEncontradoException;
import br.com.arautoapi.model.dto.acao.AcaoDTO;
import br.com.arautoapi.model.dto.unidade.UnidadeResponse;
import br.com.arautoapi.model.dto.unidade.VeiculoRequest;
import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import br.com.arautoapi.model.entity.unidade.Unidade;
import br.com.arautoapi.model.entity.unidade.Veiculo;
import br.com.arautoapi.model.entity.usuario.Usuario;
import br.com.arautoapi.model.mapper.unidade.VeiculoMapper;
import br.com.arautoapi.repository.unidade.VeiculoRepository;
import br.com.arautoapi.service.acao.AcaoService;
import br.com.arautoapi.service.bloqueio.BloqueioService;
import br.com.arautoapi.util.TextoUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class VeiculoService {

    private final AcaoService acaoService;
    private final VeiculoMapper veiculoMapper;
    private final UnidadeService unidadeService;
    private final BloqueioService bloqueioService;
    private final VeiculoRepository veiculoRepository;

    @Transactional
    public UnidadeResponse salvar(String chave, VeiculoRequest veiculoRequest, UsuarioDTO usuarioLogado) {
        log.info("Salvando o veículo... - Unidade: {} - Usuário: [{}]", chave, usuarioLogado.id());
        var autor = unidadeService.travarParaMudar(usuarioLogado);
        var unidade = unidadeService.buscar(chave);
        validarPlaca(veiculoRequest.placa());

        var veiculo = veiculoRepository.save(veiculoMapper.toEntity(veiculoRequest, unidade));
        registrar("Adicionou o veículo", veiculo, autor);
        log.info("Veículo salvo! - ID: [{}]", veiculo.getId());

        return unidadeService.detalhar(unidade);
    }

    @Transactional
    public UnidadeResponse atualizar(String chave, UUID id, VeiculoRequest veiculoRequest, UsuarioDTO usuarioLogado) {
        log.info("Atualizando o veículo... - ID: [{}] - Unidade: {} - Usuário: [{}]", id, chave, usuarioLogado.id());
        var autor = unidadeService.travarParaMudar(usuarioLogado);
        var unidade = unidadeService.buscar(chave);
        var veiculo = buscar(unidade, id);
        if (!TextoUtil.mesmaPlaca(veiculo.getPlaca(), veiculoRequest.placa())) validarPlaca(veiculoRequest.placa());

        veiculoMapper.atualizar(veiculoRequest, veiculo);
        registrar("Editou o veículo", veiculo, autor);

        return unidadeService.detalhar(unidade);
    }

    @Transactional
    public void deletar(String chave, UUID id, UsuarioDTO usuarioLogado) {
        log.info("Deletando o veículo... - ID: [{}] - Unidade: {} - Usuário: [{}]", id, chave, usuarioLogado.id());
        var autor = unidadeService.travarParaMudar(usuarioLogado);
        var veiculo = buscar(unidadeService.buscar(chave), id);

        veiculoRepository.delete(veiculo);
        registrar("Removeu o veículo", veiculo, autor);
    }

    private Veiculo buscar(Unidade unidade, UUID id) {
        return veiculoRepository.findByIdAndUnidade(id, unidade)
                .orElseThrow(() -> {
                    log.error("O veículo não está mais na unidade! - ID: [{}]", id);
                    return new VeiculoNaoEncontradoException("O veículo não está mais na unidade!");
                });
    }

    private void validarPlaca(String placa) {
        if (veiculoRepository.existsByPlacaBusca(TextoUtil.normalizarPlaca(placa))) {
            log.error("A placa já está em uma unidade!");
            throw new PlacaRepetidaException("A placa já está em uma unidade!");
        }

        bloqueioService.validarPlacaLivre(placa);
    }

    private void registrar(String descricao, Veiculo veiculo, Usuario autor) {
        acaoService.salvar(AcaoDTO.sobreVeiculo(descricao, veiculo.getPlaca(), veiculo.getUnidade().getEndereco()), autor);
    }
}