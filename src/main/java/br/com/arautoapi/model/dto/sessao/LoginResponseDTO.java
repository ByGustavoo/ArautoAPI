package br.com.arautoapi.model.dto.sessao;

import br.com.arautoapi.model.dto.usuario.UsuarioResponseDTO;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Representa o resultado do Login.")
public record LoginResponseDTO(

        UsuarioResponseDTO usuario,

        @Schema(description = "Quando verdadeiro, a sessão só abre depois que a pessoa cria a própria senha")
        boolean senhaProvisoria

) {}