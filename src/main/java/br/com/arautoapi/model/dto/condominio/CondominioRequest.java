package br.com.arautoapi.model.dto.condominio;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Representa o nome novo do condomínio.")
public record CondominioRequest(

        String nome

) {}