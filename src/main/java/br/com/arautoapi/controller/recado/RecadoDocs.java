package br.com.arautoapi.controller.recado;

import br.com.arautoapi.exceptions.dto.ErrorResponse;
import br.com.arautoapi.model.dto.recado.LeituraRecadosRequest;
import br.com.arautoapi.model.dto.recado.RecadoRequest;
import br.com.arautoapi.model.dto.recado.RecadoResolvidoResponse;
import br.com.arautoapi.model.dto.recado.RecadoResponse;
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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.UUID;

@Tag(name = "Recados", description = "Endpoints relacionados aos recados do turno")
public interface RecadoDocs {

    @PostMapping
    @Operation(
            summary = "Escreve um recado",
            description = "Porteiro e síndico escrevem. Para quem escreveu, o recado já nasce lido.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Recado escrito com sucesso!"),
            @ApiResponse(
                    responseCode = "400",
                    description = "O endereço ou o corpo está em um formato inválido!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "401",
                    description = "Não há sessão aberta!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<RecadoResponse> salvarRecado(
            @RequestBody RecadoRequest recadoRequest,
            @Parameter(hidden = true)
            @AuthenticationPrincipal UsuarioDTO usuarioLogado);

    @PostMapping("/leituras")
    @Operation(
            summary = "Marca recados como lidos",
            description = "Vale só para quem está na sessão. Marcar de novo não faz nada.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Recados marcados com sucesso!"),
            @ApiResponse(
                    responseCode = "400",
                    description = "O endereço ou o corpo está em um formato inválido!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "401",
                    description = "Não há sessão aberta!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "404",
                    description = "O recado não existe mais!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<Void> salvarLeituras(
            @RequestBody LeituraRecadosRequest leituraRecadosRequest,
            @Parameter(hidden = true)
            @AuthenticationPrincipal UsuarioDTO usuarioLogado);

    @PostMapping("/{id}/resolucao")
    @Operation(
            summary = "Resolve um recado",
            description = "Qualquer pessoa resolve qualquer recado. Se já estava resolvido, fica quem resolveu primeiro.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Recado resolvido com sucesso!"),
            @ApiResponse(
                    responseCode = "400",
                    description = "O endereço ou o corpo está em um formato inválido!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "401",
                    description = "Não há sessão aberta!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "404",
                    description = "O recado não existe mais!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<RecadoResolvidoResponse> salvarResolucao(
            @PathVariable UUID id,
            @Parameter(hidden = true)
            @AuthenticationPrincipal UsuarioDTO usuarioLogado);

    @DeleteMapping("/{id}/resolucao")
    @Operation(
            summary = "Reabre um recado",
            description = "Se o recado já estava em aberto, não faz nada.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Recado reaberto com sucesso!"),
            @ApiResponse(
                    responseCode = "400",
                    description = "O endereço ou o corpo está em um formato inválido!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "401",
                    description = "Não há sessão aberta!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "404",
                    description = "O recado não existe mais!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<Void> deletarResolucao(
            @PathVariable UUID id,
            @Parameter(hidden = true)
            @AuthenticationPrincipal UsuarioDTO usuarioLogado);
}