package br.com.arautoapi.model.dto.unidade;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Representa os dados da unidade que podem mudar.")
public record AtualizarUnidadeRequest(

        String ramal,

        @Schema(description = "A lista inteira, que toma o lugar da anterior")
        List<String> vagas

) {}