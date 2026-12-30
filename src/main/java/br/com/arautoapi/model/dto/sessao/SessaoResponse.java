package br.com.arautoapi.model.dto.sessao;

import br.com.arautoapi.model.dto.usuario.UsuarioResponse;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Representa a situação do sistema quando a página abre.")
public record SessaoResponse(

        @Schema(description = "Falso enquanto o condomínio, os síndicos e os porteiros não foram cadastrados")
        boolean preparado,

        @Schema(description = "Quem está com a sessão aberta, ou nulo quando não há ninguém")
        UsuarioResponse usuario

) {}