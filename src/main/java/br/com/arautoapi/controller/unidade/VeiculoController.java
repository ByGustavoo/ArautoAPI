package br.com.arautoapi.controller.unidade;

import br.com.arautoapi.model.dto.unidade.UnidadeResponse;
import br.com.arautoapi.model.dto.unidade.VeiculoRequest;
import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import br.com.arautoapi.service.unidade.VeiculoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/unidades/{chave}/veiculos")
public class VeiculoController implements VeiculoDocs {

    private final VeiculoService veiculoService;

    @Override
    public ResponseEntity<UnidadeResponse> salvarVeiculo(String chave, VeiculoRequest veiculoRequest, UsuarioDTO usuarioLogado) {
        return ResponseEntity.status(HttpStatus.CREATED).body(veiculoService.salvar(chave, veiculoRequest, usuarioLogado));
    }

    @Override
    public ResponseEntity<UnidadeResponse> atualizarVeiculo(String chave, UUID id, VeiculoRequest veiculoRequest, UsuarioDTO usuarioLogado) {
        return ResponseEntity.ok(veiculoService.atualizar(chave, id, veiculoRequest, usuarioLogado));
    }

    @Override
    public ResponseEntity<Void> deletarVeiculo(String chave, UUID id, UsuarioDTO usuarioLogado) {
        veiculoService.deletar(chave, id, usuarioLogado);
        return ResponseEntity.noContent().build();
    }
}