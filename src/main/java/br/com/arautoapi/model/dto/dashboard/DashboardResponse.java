package br.com.arautoapi.model.dto.dashboard;

import br.com.arautoapi.model.dto.encomenda.EncomendaPendenteResponse;
import br.com.arautoapi.model.dto.relatorio.EntradasPorDiaResponse;
import br.com.arautoapi.model.dto.relatorio.TotalDaUnidadeResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Representa a tela do Dashboard.")
public record DashboardResponse(

        @Schema(description = "Todos os dias do período, inclusive os zerados")
        List<EntradasPorDiaResponse> entradasPorDia,

        @Schema(description = "Maior total primeiro")
        List<TotalDaUnidadeResponse> visitasPorUnidade,

        @Schema(description = "As que chegaram no período, sem contar volumes")
        List<TotalDaUnidadeResponse> encomendasPorUnidade,

        @Schema(description = "Não depende do período")
        int entradasDeHoje,

        @Schema(description = "Média de entradas até esta hora nos dias anteriores, até 30")
        int normalAteEstaHora,

        int entradasNegadas,

        @Schema(description = "Nula quando não houve entrada negada no período")
        UltimaNegadaResponse ultimaNegada,

        @Schema(description = "Nulo quando começaria antes dos últimos 90 dias")
        PeriodoAnteriorResponse periodoAnterior,

        @Schema(description = "Todas as de agora")
        List<EncomendaPendenteResponse> encomendasPendentes

) {}