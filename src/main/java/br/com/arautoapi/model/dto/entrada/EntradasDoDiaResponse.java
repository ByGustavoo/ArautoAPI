package br.com.arautoapi.model.dto.entrada;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.List;

@Schema(description = "Representa as entradas de um dia.")
public record EntradasDoDiaResponse(

        LocalDate dia,

        @Schema(description = "Até onde o calendário deixa voltar")
        LocalDate primeiroDia,

        List<RegistroDeEntradaResponse> entradas

) {}