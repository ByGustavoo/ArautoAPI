package br.com.arautoapi.controller.acao;

import br.com.arautoapi.model.dto.acao.RegistroDeAcoesResponse;
import br.com.arautoapi.model.dto.relatorio.PeriodoDTO;
import br.com.arautoapi.service.acao.AcaoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/acoes")
public class AcaoController implements AcaoDocs {

    private final AcaoService acaoService;

    @Override
    public ResponseEntity<RegistroDeAcoesResponse> listarAcoes(LocalDate inicio, LocalDate fim) {
        return ResponseEntity.ok(acaoService.buscar(new PeriodoDTO(inicio, fim)));
    }
}