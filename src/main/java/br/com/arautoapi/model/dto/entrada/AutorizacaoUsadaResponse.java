package br.com.arautoapi.model.dto.entrada;

import br.com.arautoapi.model.dto.autorizacao.ValidadeResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Representa a autorização usada na entrada, com a validade daquele momento.")
public record AutorizacaoUsadaResponse(

        UUID id,

        ValidadeResponse validade

) {}