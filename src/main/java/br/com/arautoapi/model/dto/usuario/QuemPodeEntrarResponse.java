package br.com.arautoapi.model.dto.usuario;

import br.com.arautoapi.enums.PerfilUsuario;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Representa um nome que aparece na tela de entrar.")
public record QuemPodeEntrarResponse(

        UUID id,

        String nome,

        PerfilUsuario perfil

) {}