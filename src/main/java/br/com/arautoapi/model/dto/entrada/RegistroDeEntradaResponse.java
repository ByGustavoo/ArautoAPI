package br.com.arautoapi.model.dto.entrada;

import br.com.arautoapi.enums.SituacaoDaEntrada;
import br.com.arautoapi.enums.TipoPessoa;
import br.com.arautoapi.model.dto.autoria.AutoriaResponse;
import br.com.arautoapi.model.dto.unidade.EnderecoUnidadeResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Representa uma entrada registrada, negada ou anulada.")
public record RegistroDeEntradaResponse(

        UUID id,

        String nome,

        TipoPessoa tipo,

        String empresa,

        String placa,

        @Schema(description = "Nulo só em entrada negada sem destino")
        EnderecoUnidadeResponse unidade,

        LocalDateTime dataHora,

        SituacaoDaEntrada situacao,

        String liberadoPor,

        AutorizacaoUsadaResponse autorizacao,

        String porteiro,

        String motivo,

        AutoriaResponse anulacao

) {}