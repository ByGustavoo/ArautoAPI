package br.com.arautoapi.model.dto.consulta;

import br.com.arautoapi.enums.TipoPessoa;
import br.com.arautoapi.model.dto.unidade.EnderecoUnidadeResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Representa uma entrada no histórico da pessoa ou da unidade.")
public record VisitaResponse(

        UUID id,

        String nome,

        TipoPessoa tipo,

        String empresa,

        LocalDateTime dataHora,

        EnderecoUnidadeResponse unidade,

        @Schema(description = "Quem liberou a entrada")
        String morador,

        String porteiro,

        boolean negada

) {}