package br.com.arautoapi.model.dto.bloqueio;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Representa um bloqueio com a última tentativa de entrada.")
public record BloqueioDetalhadoResponse(

        UUID id,

        String nome,

        String placa,

        String motivo,

        @Schema(description = "Nome e cargo que a pessoa tinha no dia do bloqueio")
        String bloqueadoPor,

        LocalDate data,

        LocalDateTime bloqueadoEm,

        @Schema(description = "Entrada negada mais recente desde o dia do bloqueio")
        LocalDateTime ultimaTentativa

) {}