package br.com.arautoapi.model.dto.recado;

import br.com.arautoapi.enums.CategoriaRecado;
import br.com.arautoapi.model.dto.autoria.AutoriaResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Representa um recado já resolvido.")
public record RecadoResolvidoResponse(

        UUID id,

        CategoriaRecado categoria,

        String texto,

        String autor,

        LocalDateTime dataHora,

        @Schema(description = "Se quem está na sessão já leu")
        boolean lido,

        AutoriaResponse resolucao

) {}