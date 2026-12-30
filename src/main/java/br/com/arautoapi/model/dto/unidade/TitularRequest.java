package br.com.arautoapi.model.dto.unidade;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Representa o titular informado no cadastro da unidade.")
public record TitularRequest(

        String nome,

        String telefone

) {}