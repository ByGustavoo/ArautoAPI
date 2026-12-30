package br.com.arautoapi.model.dto.turno;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Representa quem está na portaria e desde quando.")
public record TurnoResponse(

        UUID idPorteiro,

        String porteiro,

        LocalDateTime inicio

) {}