package br.com.arautoapi.model.dto.unidade;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Representa os dados de um morador.")
public record MoradorRequest(

        String nome,

        String telefone,

        boolean titular

) {}