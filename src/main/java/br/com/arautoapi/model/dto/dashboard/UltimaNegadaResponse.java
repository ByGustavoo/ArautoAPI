package br.com.arautoapi.model.dto.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Representa a última entrada negada do período.")
public record UltimaNegadaResponse(

        String nome,

        LocalDateTime dataHora

) {}