package br.com.arautoapi.model.dto.entrada;

import br.com.arautoapi.enums.TipoPessoa;
import br.com.arautoapi.model.dto.unidade.EnderecoUnidadeResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Representa uma entrada registrada, como a Portaria mostra.")
public record EntradaResponse(

        UUID id,

        String nome,

        TipoPessoa tipo,

        String empresa,

        String placa,

        EnderecoUnidadeResponse unidade,

        LocalDateTime dataHora

) {}