package br.com.arautoapi.model.dto.autorizacao;

import br.com.arautoapi.model.dto.autoria.AutoriaResponse;
import br.com.arautoapi.model.dto.unidade.EnderecoUnidadeResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Representa uma autorização que ainda não terminou.")
public record AutorizacaoResponse(

        UUID id,

        String nome,

        String placa,

        EnderecoUnidadeResponse unidade,

        ValidadeResponse validade,

        String quemPediu,

        String registradaPor,

        LocalDateTime registradaEm,

        @Schema(description = "Só a última edição")
        AutoriaResponse alteracao,

        @Schema(description = "Hora da entrada mais recente de hoje com esta autorização")
        LocalDateTime entrouEm

) {}