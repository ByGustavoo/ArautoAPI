package br.com.arautoapi.model.dto.turno;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Representa o que aconteceu desde o início do turno.")
public record NumerosDoTurnoResponse(

        int entradas,

        int entradasNegadas,

        @Schema(description = "Mesmo as já retiradas")
        int encomendasQueChegaram,

        int encomendasRetiradas

) {}