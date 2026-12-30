package br.com.arautoapi.model.dto.condominio;

import br.com.arautoapi.model.dto.autoria.AutoriaResponse;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Representa o condomínio.")
public record CondominioResponse(

        String nome,

        AutoriaResponse cadastro,

        @Schema(description = "A última troca de nome, ou nulo quando o nome nunca mudou")
        AutoriaResponse mudanca

) {}