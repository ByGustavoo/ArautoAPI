package br.com.arautoapi.model.dto.encomenda;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Representa a tela de Encomendas.")
public record EncomendasResponse(

        @Schema(description = "A que chegou primeiro vem primeiro")
        List<EncomendaPendenteResponse> pendentes,

        @Schema(description = "As dos últimos 30 dias, a mais recente primeiro")
        List<RetiradaResponse> retiradas

) {}