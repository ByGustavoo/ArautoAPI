package br.com.arautoapi.model.dto.bloqueio;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Representa o motivo do desbloqueio.")
public record DesbloqueioRequest(

        String motivo

) {}