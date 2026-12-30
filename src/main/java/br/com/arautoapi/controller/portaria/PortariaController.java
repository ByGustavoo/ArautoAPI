package br.com.arautoapi.controller.portaria;

import br.com.arautoapi.model.dto.portaria.PainelPortariaResponse;
import br.com.arautoapi.model.dto.portaria.ResumoPortariaResponse;
import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import br.com.arautoapi.service.portaria.PortariaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/portaria")
public class PortariaController implements PortariaDocs {

    private final PortariaService portariaService;

    @Override
    public ResponseEntity<PainelPortariaResponse> buscarPainel(UsuarioDTO usuarioLogado) {
        return ResponseEntity.ok(portariaService.buscarPainel(usuarioLogado));
    }

    @Override
    public ResponseEntity<ResumoPortariaResponse> buscarResumo(UsuarioDTO usuarioLogado) {
        return ResponseEntity.ok(portariaService.buscarResumo(usuarioLogado));
    }
}