package br.com.arautoapi.model.dto.usuario;

import br.com.arautoapi.enums.PerfilUsuario;

import java.util.UUID;

public record UsuarioDTO(

        UUID id,

        String nome,

        String usuario,

        PerfilUsuario perfil,

        String cargo,

        String turno

) {}