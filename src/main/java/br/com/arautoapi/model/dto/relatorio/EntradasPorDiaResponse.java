package br.com.arautoapi.model.dto.relatorio;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(description = "Representa quantas pessoas entraram em um dia.")
public record EntradasPorDiaResponse(

        LocalDate dia,

        int visitantes,

        int entregadores

) {}