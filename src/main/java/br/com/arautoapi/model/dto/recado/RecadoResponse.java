package br.com.arautoapi.model.dto.recado;

import br.com.arautoapi.enums.CategoriaRecado;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Representa um recado do turno.")
public record RecadoResponse(

        UUID id,

        CategoriaRecado categoria,

        String texto,

        String autor,

        LocalDateTime dataHora,

        @Schema(description = "Se quem está na sessão já leu")
        boolean lido

) {}