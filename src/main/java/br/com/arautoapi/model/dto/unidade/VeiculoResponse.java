package br.com.arautoapi.model.dto.unidade;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Representa um veículo da unidade.")
public record VeiculoResponse(

        UUID id,

        String modelo,

        String cor,

        String placa

) {}