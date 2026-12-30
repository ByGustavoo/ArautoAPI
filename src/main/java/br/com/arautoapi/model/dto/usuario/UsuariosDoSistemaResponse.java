package br.com.arautoapi.model.dto.usuario;

import br.com.arautoapi.model.dto.turno.TurnoResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Representa a tela de Usuários.")
public record UsuariosDoSistemaResponse(

        List<UsuarioDoSistemaResponse> usuarios,

        @Schema(description = "Nulo quando não há ninguém na portaria")
        TurnoResponse turnoAtual

) {}