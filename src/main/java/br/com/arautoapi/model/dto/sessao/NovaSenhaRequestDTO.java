package br.com.arautoapi.model.dto.sessao;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Representa a troca da senha provisória no primeiro acesso.")
public record NovaSenhaRequestDTO(

        String usuario,

        String senhaProvisoria,

        String novaSenha

) {}