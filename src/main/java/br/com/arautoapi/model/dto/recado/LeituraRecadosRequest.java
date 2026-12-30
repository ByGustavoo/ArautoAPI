package br.com.arautoapi.model.dto.recado;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.UUID;

@Schema(description = "Representa os recados que a pessoa acabou de ler.")
public record LeituraRecadosRequest(

        List<UUID> idsDosRecados

) {}