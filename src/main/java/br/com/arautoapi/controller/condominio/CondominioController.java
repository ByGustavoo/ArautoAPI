package br.com.arautoapi.controller.condominio;

import br.com.arautoapi.model.dto.condominio.CondominioRequest;
import br.com.arautoapi.model.dto.condominio.CondominioResponse;
import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import br.com.arautoapi.service.condominio.CondominioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/condominio")
public class CondominioController implements CondominioDocs {

    private final CondominioService condominioService;

    @Override
    public ResponseEntity<CondominioResponse> buscarCondominio() {
        return condominioService.buscar()
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @Override
    public ResponseEntity<CondominioResponse> atualizarCondominio(CondominioRequest condominioRequest, UsuarioDTO usuarioLogado) {
        return ResponseEntity.ok(condominioService.atualizar(condominioRequest, usuarioLogado));
    }
}