package br.com.arautoapi.model.dto.consulta;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Representa o resultado da busca da Portaria.")
public record ConsultaResponse(

        @Schema(description = "Falso quando só há nomes parecidos")
        boolean encontrou,

        List<PessoaConsultadaResponse> pessoas

) {}