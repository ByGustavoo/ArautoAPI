package br.com.arautoapi.controller.condominio;

import br.com.arautoapi.exceptions.dto.ErrorResponse;
import br.com.arautoapi.model.dto.condominio.CondominioRequest;
import br.com.arautoapi.model.dto.condominio.CondominioResponse;
import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Tag(name = "Condomínio", description = "Endpoints relacionados ao condomínio")
public interface CondominioDocs {

    @GetMapping
    @Operation(
            summary = "Busca o condomínio",
            description = "Não exige sessão, porque a tela de entrar mostra o nome do condomínio.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Condomínio retornado com sucesso!"),
            @ApiResponse(
                    responseCode = "204",
                    description = "O sistema ainda não foi preparado!",
                    content = @Content),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<CondominioResponse> buscarCondominio();

    @PutMapping
    @Operation(
            summary = "Muda o nome do condomínio",
            description = "Tira os espaços a mais. Com o mesmo nome de antes, não grava nada.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Nome atualizado com sucesso!"),
            @ApiResponse(
                    responseCode = "400",
                    description = "O endereço ou o corpo está em um formato inválido!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "401",
                    description = "Não há sessão aberta!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "403",
                    description = "Só o síndico pode fazer isso!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<CondominioResponse> atualizarCondominio(
            @RequestBody CondominioRequest condominioRequest,
            @Parameter(hidden = true)
            @AuthenticationPrincipal UsuarioDTO usuarioLogado);
}