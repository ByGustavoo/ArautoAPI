package br.com.arautoapi.controller.bloqueio;

import br.com.arautoapi.model.dto.bloqueio.BloqueioDetalhadoResponse;
import br.com.arautoapi.model.dto.bloqueio.BloqueioRequest;
import br.com.arautoapi.model.dto.bloqueio.BloqueioResponse;
import br.com.arautoapi.model.dto.bloqueio.DesbloqueioRequest;
import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import br.com.arautoapi.service.bloqueio.BloqueioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/bloqueios")
public class BloqueioController implements BloqueioDocs {

    private final BloqueioService bloqueioService;

    @Override
    public ResponseEntity<List<BloqueioDetalhadoResponse>> listarBloqueios() {
        return ResponseEntity.ok(bloqueioService.listar());
    }

    @Override
    public ResponseEntity<BloqueioResponse> salvarBloqueio(BloqueioRequest bloqueioRequest, UsuarioDTO usuarioLogado) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bloqueioService.salvar(bloqueioRequest, usuarioLogado));
    }

    @Override
    public ResponseEntity<Void> salvarDesbloqueio(UUID id, DesbloqueioRequest desbloqueioRequest, UsuarioDTO usuarioLogado) {
        bloqueioService.desbloquear(id, desbloqueioRequest, usuarioLogado);
        return ResponseEntity.noContent().build();
    }
}