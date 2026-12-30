package br.com.arautoapi.controller.usuario;

import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import br.com.arautoapi.model.dto.usuario.UsuarioDoSistemaResponse;
import br.com.arautoapi.model.dto.usuario.UsuarioRequest;
import br.com.arautoapi.model.dto.usuario.UsuariosDoSistemaResponse;
import br.com.arautoapi.service.usuario.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/usuarios")
public class UsuarioController implements UsuarioDocs {

    private final UsuarioService usuarioService;

    @Override
    public ResponseEntity<UsuariosDoSistemaResponse> listarUsuarios() {
        return ResponseEntity.ok(usuarioService.listar());
    }

    @Override
    public ResponseEntity<UsuarioDoSistemaResponse> salvarUsuario(UsuarioRequest usuarioRequest, UsuarioDTO usuarioLogado) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.salvar(usuarioRequest, usuarioLogado));
    }

    @Override
    public ResponseEntity<Void> salvarDesativacao(UUID id, UsuarioDTO usuarioLogado) {
        usuarioService.desativar(id, usuarioLogado);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<UsuarioDoSistemaResponse> atualizarUsuario(UUID id, UsuarioRequest usuarioRequest, UsuarioDTO usuarioLogado) {
        return ResponseEntity.ok(usuarioService.atualizar(id, usuarioRequest, usuarioLogado));
    }

    @Override
    public ResponseEntity<Void> deletarDesativacao(UUID id, UsuarioDTO usuarioLogado) {
        usuarioService.reativar(id, usuarioLogado);
        return ResponseEntity.noContent().build();
    }
}