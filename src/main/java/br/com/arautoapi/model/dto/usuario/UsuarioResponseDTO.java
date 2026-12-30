package br.com.arautoapi.model.dto.usuario;

import br.com.arautoapi.enums.PerfilUsuario;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Representa quem está usando o sistema.")
public record UsuarioResponseDTO(

        UUID id,

        String nome,

        String usuario,

        PerfilUsuario perfil,

        String cargo,

        String turno

) {}