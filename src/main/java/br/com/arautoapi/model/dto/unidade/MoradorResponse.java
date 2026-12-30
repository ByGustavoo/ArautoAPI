package br.com.arautoapi.model.dto.unidade;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Representa um morador.")
public record MoradorResponse(

        UUID id,

        String nome,

        String telefone,

        boolean titular

) {}