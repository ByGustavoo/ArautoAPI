package br.com.arautoapi.model.dto.encomenda;

import br.com.arautoapi.model.dto.unidade.EnderecoUnidadeResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Representa uma encomenda que chegou.")
public record EncomendaResponse(

        UUID id,

        EnderecoUnidadeResponse unidade,

        String destinatario,

        int volumes,

        String descricao,

        String transportadora,

        LocalDateTime chegada,

        String recebidaPor

) {}