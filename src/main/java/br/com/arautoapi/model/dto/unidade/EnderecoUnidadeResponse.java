package br.com.arautoapi.model.dto.unidade;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Representa um apartamento, com bloco e número, ou uma casa.")
public record EnderecoUnidadeResponse(

        String bloco,

        String apartamento,

        String casa

) {}