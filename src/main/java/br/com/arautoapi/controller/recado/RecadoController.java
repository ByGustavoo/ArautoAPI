package br.com.arautoapi.controller.recado;

import br.com.arautoapi.model.dto.recado.LeituraRecadosRequest;
import br.com.arautoapi.model.dto.recado.RecadoRequest;
import br.com.arautoapi.model.dto.recado.RecadoResolvidoResponse;
import br.com.arautoapi.model.dto.recado.RecadoResponse;
import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import br.com.arautoapi.service.recado.RecadoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/recados")
public class RecadoController implements RecadoDocs {

    private final RecadoService recadoService;

    @Override
    public ResponseEntity<RecadoResponse> salvarRecado(RecadoRequest recadoRequest, UsuarioDTO usuarioLogado) {
        return ResponseEntity.status(HttpStatus.CREATED).body(recadoService.salvar(recadoRequest, usuarioLogado));
    }

    @Override
    public ResponseEntity<Void> salvarLeituras(LeituraRecadosRequest leituraRecadosRequest, UsuarioDTO usuarioLogado) {
        recadoService.marcarComoLidos(leituraRecadosRequest, usuarioLogado);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<RecadoResolvidoResponse> salvarResolucao(UUID id, UsuarioDTO usuarioLogado) {
        return ResponseEntity.status(HttpStatus.CREATED).body(recadoService.resolver(id, usuarioLogado));
    }

    @Override
    public ResponseEntity<Void> deletarResolucao(UUID id, UsuarioDTO usuarioLogado) {
        recadoService.reabrir(id, usuarioLogado);
        return ResponseEntity.noContent().build();
    }
}