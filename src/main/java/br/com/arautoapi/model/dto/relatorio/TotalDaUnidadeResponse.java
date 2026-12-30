package br.com.arautoapi.model.dto.relatorio;

import br.com.arautoapi.model.dto.unidade.EnderecoUnidadeResponse;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Representa quantas visitas ou encomendas uma unidade recebeu.")
public record TotalDaUnidadeResponse(

        EnderecoUnidadeResponse unidade,

        int total,

        @Schema(description = "O titular de hoje, ou nulo quando a unidade está vazia")
        String titular

) {}