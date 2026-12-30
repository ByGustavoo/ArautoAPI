package br.com.arautoapi.model.dto.turno;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Representa o porteiro que assume a portaria.")
public record TurnoRequest(

        UUID idPorteiro

) {}