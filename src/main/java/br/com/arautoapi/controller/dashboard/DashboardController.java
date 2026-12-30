package br.com.arautoapi.controller.dashboard;

import br.com.arautoapi.model.dto.dashboard.DashboardResponse;
import br.com.arautoapi.model.dto.relatorio.PeriodoDTO;
import br.com.arautoapi.service.dashboard.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/dashboard")
public class DashboardController implements DashboardDocs {

    private final DashboardService dashboardService;

    @Override
    public ResponseEntity<DashboardResponse> buscarDashboard(LocalDate inicio, LocalDate fim) {
        return ResponseEntity.ok(dashboardService.buscar(new PeriodoDTO(inicio, fim)));
    }
}