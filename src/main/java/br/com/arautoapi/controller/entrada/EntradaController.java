package br.com.arautoapi.controller.entrada;

import br.com.arautoapi.model.dto.consulta.VisitaResponse;
import br.com.arautoapi.model.dto.entrada.EntradaNegadaRequest;
import br.com.arautoapi.model.dto.entrada.EntradaRequest;
import br.com.arautoapi.model.dto.entrada.EntradasDoDiaResponse;
import br.com.arautoapi.model.dto.entrada.RegistroDeEntradaResponse;
import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import br.com.arautoapi.service.entrada.EntradaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/entradas")
public class EntradaController implements EntradaDocs {

    private final EntradaService entradaService;

    @Override
    public ResponseEntity<EntradasDoDiaResponse> buscarEntradas(LocalDate dia) {
        return ResponseEntity.ok(entradaService.buscarDoDia(dia));
    }

    @Override
    public ResponseEntity<VisitaResponse> salvarEntrada(EntradaRequest entradaRequest, UsuarioDTO usuarioLogado) {
        return ResponseEntity.status(HttpStatus.CREATED).body(entradaService.salvar(entradaRequest, usuarioLogado));
    }

    @Override
    public ResponseEntity<VisitaResponse> salvarEntradaNegada(EntradaNegadaRequest entradaNegadaRequest, UsuarioDTO usuarioLogado) {
        return ResponseEntity.status(HttpStatus.CREATED).body(entradaService.salvarNegada(entradaNegadaRequest, usuarioLogado));
    }

    @Override
    public ResponseEntity<RegistroDeEntradaResponse> salvarAnulacao(UUID id, UsuarioDTO usuarioLogado) {
        return ResponseEntity.status(HttpStatus.CREATED).body(entradaService.anular(id, usuarioLogado));
    }
}