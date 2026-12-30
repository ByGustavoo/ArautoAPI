package br.com.arautoapi.model.dto.bloqueio;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Representa os dados de um bloqueio, com nome, placa ou os dois.")
public record BloqueioRequest(

        String nome,

        String placa,

        String motivo

) {}