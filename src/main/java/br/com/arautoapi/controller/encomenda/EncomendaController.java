package br.com.arautoapi.controller.encomenda;

import br.com.arautoapi.model.dto.encomenda.EncomendaRequest;
import br.com.arautoapi.model.dto.encomenda.EncomendaResponse;
import br.com.arautoapi.model.dto.encomenda.EncomendasResponse;
import br.com.arautoapi.model.dto.encomenda.RetiradaRequest;
import br.com.arautoapi.model.dto.encomenda.RetiradaResponse;
import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import br.com.arautoapi.service.encomenda.EncomendaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/encomendas")
public class EncomendaController implements EncomendaDocs {

    private final EncomendaService encomendaService;

    @Override
    public ResponseEntity<EncomendasResponse> listarEncomendas() {
        return ResponseEntity.ok(encomendaService.listar());
    }

    @Override
    public ResponseEntity<EncomendaResponse> salvarEncomenda(EncomendaRequest encomendaRequest, UsuarioDTO usuarioLogado) {
        return ResponseEntity.status(HttpStatus.CREATED).body(encomendaService.salvar(encomendaRequest, usuarioLogado));
    }

    @Override
    public ResponseEntity<RetiradaResponse> salvarRetirada(UUID id, RetiradaRequest retiradaRequest, UsuarioDTO usuarioLogado) {
        return ResponseEntity.status(HttpStatus.CREATED).body(encomendaService.retirar(id, retiradaRequest, usuarioLogado));
    }
}