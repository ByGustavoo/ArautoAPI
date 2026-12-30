package br.com.arautoapi.model.dto.encomenda;

import br.com.arautoapi.model.dto.unidade.EnderecoUnidadeRequest;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Representa os dados de uma encomenda que chegou.")
public record EncomendaRequest(

        EnderecoUnidadeRequest unidade,

        @Schema(description = "Texto livre: não precisa ser morador")
        String destinatario,

        String transportadora,

        int volumes,

        String descricao

) {}