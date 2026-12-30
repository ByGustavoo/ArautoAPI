package br.com.arautoapi.controller.unidade;

import br.com.arautoapi.model.dto.unidade.MoradorRequest;
import br.com.arautoapi.model.dto.unidade.RemocaoDeMoradorDTO;
import br.com.arautoapi.model.dto.unidade.UnidadeResponse;
import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import br.com.arautoapi.service.unidade.MoradorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/unidades/{chave}/moradores")
public class MoradorController implements MoradorDocs {

    private final MoradorService moradorService;

    @Override
    public ResponseEntity<UnidadeResponse> salvarMorador(String chave, MoradorRequest moradorRequest, UsuarioDTO usuarioLogado) {
        return ResponseEntity.status(HttpStatus.CREATED).body(moradorService.salvar(chave, moradorRequest, usuarioLogado));
    }

    @Override
    public ResponseEntity<UnidadeResponse> atualizarMorador(String chave, UUID id, MoradorRequest moradorRequest, UsuarioDTO usuarioLogado) {
        return ResponseEntity.ok(moradorService.atualizar(chave, id, moradorRequest, usuarioLogado));
    }

    @Override
    public ResponseEntity<Void> deletarMorador(String chave, UUID id, UUID idNovoTitular, UsuarioDTO usuarioLogado) {
        moradorService.deletar(new RemocaoDeMoradorDTO(chave, id, idNovoTitular), usuarioLogado);
        return ResponseEntity.noContent().build();
    }
}