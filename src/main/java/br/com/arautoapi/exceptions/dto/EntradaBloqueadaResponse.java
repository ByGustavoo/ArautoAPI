package br.com.arautoapi.exceptions.dto;

import br.com.arautoapi.model.dto.bloqueio.BloqueioResponse;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Erro da entrada bloqueada, com o bloqueio que a impediu")
public record EntradaBloqueadaResponse(

        @JsonUnwrapped
        ErrorResponse erro,

        BloqueioResponse bloqueio

) {}