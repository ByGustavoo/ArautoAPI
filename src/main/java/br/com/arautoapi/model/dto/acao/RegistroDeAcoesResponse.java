package br.com.arautoapi.model.dto.acao;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Representa a tela Quem fez o quê.")
public record RegistroDeAcoesResponse(

        @Schema(description = "A mais nova primeiro")
        List<AcaoResponse> acoes,

        @Schema(description = "Todos, inclusive os desativados")
        List<UsuarioDoRegistroResponse> usuarios

) {}