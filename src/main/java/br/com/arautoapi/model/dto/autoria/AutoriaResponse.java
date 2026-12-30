package br.com.arautoapi.model.dto.autoria;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Representa quem fez algo e quando, no horário do condomínio.")
public record AutoriaResponse(

        String por,

        LocalDateTime em

) {}