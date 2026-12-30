package br.com.arautoapi.model.dto.relatorio;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Representa a tela de Relatórios.")
public record RelatorioResponse(

        @Schema(description = "Todos os dias do período, inclusive os zerados")
        List<EntradasPorDiaResponse> entradasPorDia,

        @Schema(description = "Maior total primeiro")
        List<TotalDaUnidadeResponse> visitasPorUnidade,

        @Schema(description = "As que chegaram no período, sem contar volumes")
        List<TotalDaUnidadeResponse> encomendasPorUnidade

) {}