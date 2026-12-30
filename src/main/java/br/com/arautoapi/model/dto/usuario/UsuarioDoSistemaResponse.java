package br.com.arautoapi.model.dto.usuario;

import br.com.arautoapi.enums.PerfilUsuario;
import br.com.arautoapi.model.dto.autoria.AutoriaResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Representa um usuário na tela de Usuários.")
public record UsuarioDoSistemaResponse(

        UUID id,

        String nome,

        PerfilUsuario perfil,

        String cargo,

        String turno,

        boolean ativo,

        @Schema(description = "Sem o nome de quem cadastrou quando a pessoa veio da primeira vez do sistema")
        AutoriaResponse cadastro,

        @Schema(description = "Nulo enquanto a pessoa está ativa")
        AutoriaResponse desativacao,

        @Schema(description = "Nulo quando a pessoa ainda não entrou")
        LocalDateTime ultimoAcesso

) {}