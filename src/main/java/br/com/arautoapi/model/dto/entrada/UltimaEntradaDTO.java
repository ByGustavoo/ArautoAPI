package br.com.arautoapi.model.dto.entrada;

import java.time.OffsetDateTime;
import java.util.UUID;

public record UltimaEntradaDTO(

        UUID id,

        OffsetDateTime dataHora

) {}