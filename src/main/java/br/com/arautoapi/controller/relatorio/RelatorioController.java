package br.com.arautoapi.controller.relatorio;

import br.com.arautoapi.model.dto.relatorio.PeriodoDTO;
import br.com.arautoapi.model.dto.relatorio.RelatorioResponse;
import br.com.arautoapi.service.relatorio.RelatorioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/relatorios")
public class RelatorioController implements RelatorioDocs {

    private final RelatorioService relatorioService;

    @Override
    public ResponseEntity<RelatorioResponse> buscarRelatorio(LocalDate inicio, LocalDate fim) {
        return ResponseEntity.ok(relatorioService.buscar(new PeriodoDTO(inicio, fim)));
    }
}