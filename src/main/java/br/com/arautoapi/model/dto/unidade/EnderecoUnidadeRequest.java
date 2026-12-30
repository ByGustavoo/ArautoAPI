package br.com.arautoapi.model.dto.unidade;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Representa um apartamento, com bloco e número, ou uma casa.")
public record EnderecoUnidadeRequest(

        String bloco,

        String apartamento,

        String casa

) {}