package br.com.arautoapi.model.dto.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Representa o período de mesmo tamanho logo antes.")
public record PeriodoAnteriorResponse(

        int entradas,

        int negadas

) {}