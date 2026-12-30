package br.com.arautoapi.service.unidade;

import br.com.arautoapi.exceptions.PlacaBloqueadaException;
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
import br.com.arautoapi.repository.bloqueio.BloqueioRepository;
import br.com.arautoapi.repository.unidade.VeiculoRepository;
import br.com.arautoapi.service.acao.AcaoService;
import br.com.arautoapi.util.TextoUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VeiculoService {

    private final AcaoService acaoService;
    private final VeiculoMapper veiculoMapper;
    private final UnidadeService unidadeService;
    private final VeiculoRepository veiculoRepository;
    private final BloqueioRepository bloqueioRepository;

    @Transactional
    public UnidadeResponse salvar(String chave, VeiculoRequest veiculoRequest, UsuarioDTO usuarioLogado) {
        var autor = unidadeService.travarParaMudar(usuarioLogado);
        var unidade = unidadeService.buscar(chave);
        validarPlaca(veiculoRequest.placa());

        var veiculo = veiculoRepository.save(veiculoMapper.toEntity(veiculoRequest, unidade));
        registrar("Adicionou o veículo", veiculo, autor);

        return unidadeService.detalhar(unidade);
    }

    @Transactional
    public UnidadeResponse atualizar(String chave, UUID id, VeiculoRequest veiculoRequest, UsuarioDTO usuarioLogado) {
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
        var autor = unidadeService.travarParaMudar(usuarioLogado);
        var veiculo = buscar(unidadeService.buscar(chave), id);

        veiculoRepository.delete(veiculo);
        registrar("Removeu o veículo", veiculo, autor);
    }

    private Veiculo buscar(Unidade unidade, UUID id) {
        return veiculoRepository.findByIdAndUnidade(id, unidade)
                .orElseThrow(() -> new VeiculoNaoEncontradoException("O veículo não está mais na unidade!"));
    }

    private void validarPlaca(String placa) {
        var placaBusca = TextoUtil.normalizarPlaca(placa);

        if (veiculoRepository.existsByPlacaBusca(placaBusca)) {
            throw new PlacaRepetidaException("A placa já está em uma unidade!");
        }

        if (bloqueioRepository.existsByPlacaBuscaAndDesbloqueioEmIsNull(placaBusca)) {
            throw new PlacaBloqueadaException("A placa está bloqueada!");
        }
    }

    private void registrar(String descricao, Veiculo veiculo, Usuario autor) {
        acaoService.salvar(AcaoDTO.sobreVeiculo(descricao, veiculo.getPlaca(), veiculo.getUnidade().getEndereco()), autor);
    }
}