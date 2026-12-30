package br.com.arautoapi.model.dto.encomenda;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Representa quem está retirando a encomenda.")
public record RetiradaRequest(

        String retiradaPor

) {}