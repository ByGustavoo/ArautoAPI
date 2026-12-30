package br.com.arautoapi.model.dto.sessao;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Representa o usuário e a senha digitados no Login.")
public record LoginRequestDTO(

        String usuario,

        String senha

) {}