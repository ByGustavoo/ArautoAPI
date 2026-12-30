package br.com.arautoapi.model.dto.acao;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Representa uma pessoa no filtro do registro de ações.")
public record UsuarioDoRegistroResponse(

        String nome,

        String cargo,

        boolean ativo

) {}