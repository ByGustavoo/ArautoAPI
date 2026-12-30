package br.com.arautoapi.model.dto.unidade;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Representa os dados de um veículo.")
public record VeiculoRequest(

        String placa,

        String modelo,

        String cor

) {}