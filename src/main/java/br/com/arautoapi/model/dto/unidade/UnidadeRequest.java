package br.com.arautoapi.model.dto.unidade;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Representa uma unidade nova.")
public record UnidadeRequest(

        EnderecoUnidadeRequest unidade,

        String ramal,

        List<String> vagas,

        @Schema(description = "Nulo quando a unidade começa vazia")
        TitularRequest titular

) {}