package br.com.arautoapi.model.dto.sessao;

import br.com.arautoapi.model.dto.usuario.UsuarioResponse;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Representa o resultado do Login.")
public record LoginResponse(

        UsuarioResponse usuario,

        @Schema(description = "Quando verdadeiro, a sessão só abre depois que a pessoa cria a própria senha")
        boolean senhaProvisoria

) {}