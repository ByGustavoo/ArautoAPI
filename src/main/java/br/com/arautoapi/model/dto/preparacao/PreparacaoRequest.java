package br.com.arautoapi.model.dto.preparacao;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Representa os nomes informados na primeira vez que o sistema é aberto.")
public record PreparacaoRequest(

        String condominio,

        List<String> sindicos,

        List<String> porteiros

) {}