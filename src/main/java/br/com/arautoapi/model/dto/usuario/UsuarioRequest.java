package br.com.arautoapi.model.dto.usuario;

import br.com.arautoapi.enums.PerfilUsuario;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Representa os dados de um usuário informados pelo síndico.")
public record UsuarioRequest(

        String nome,

        PerfilUsuario perfil,

        @Schema(description = "Horário do porteiro, como 06h às 18h. Nulo para o síndico e para quem não tem horário fixo")
        String turno

) {}