package br.com.arautoapi.controller.bloqueio;

import br.com.arautoapi.exceptions.dto.ErrorResponse;
import br.com.arautoapi.model.dto.bloqueio.BloqueioDetalhadoResponse;
import br.com.arautoapi.model.dto.bloqueio.BloqueioRequest;
import br.com.arautoapi.model.dto.bloqueio.BloqueioResponse;
import br.com.arautoapi.model.dto.bloqueio.DesbloqueioRequest;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.UUID;

@Tag(name = "Bloqueios", description = "Endpoints relacionados aos bloqueios")
public interface BloqueioDocs {

    @GetMapping
    @Operation(
            summary = "Lista os bloqueios",
            description = "Retorna os que valem agora, do mais novo para o mais antigo, com a última tentativa de entrada.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Bloqueios retornados com sucesso!"),
            @ApiResponse(
                    responseCode = "401",
                    description = "Não há sessão aberta!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<List<BloqueioDetalhadoResponse>> listarBloqueios();

    @PostMapping
    @Operation(
            summary = "Bloqueia uma pessoa ou uma placa",
            description = "O bloqueio não tem prazo e cancela na hora as autorizações com o mesmo nome ou a mesma placa. Nome já bloqueado com uma placa nova é aceito.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Bloqueio registrado com sucesso!"),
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
                    responseCode = "409",
                    description = "A pessoa ou a placa já está bloqueada!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<BloqueioResponse> salvarBloqueio(
            @RequestBody BloqueioRequest bloqueioRequest,
            @Parameter(hidden = true)
            @AuthenticationPrincipal UsuarioDTO usuarioLogado);

    @PostMapping("/{id}/desbloqueio")
    @Operation(
            summary = "Desbloqueia uma pessoa ou uma placa",
            description = "O motivo pode ser nulo. As autorizações canceladas pelo bloqueio não voltam.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Desbloqueio registrado com sucesso!"),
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
                    responseCode = "404",
                    description = "O bloqueio não existe mais!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<Void> salvarDesbloqueio(
            @PathVariable UUID id,
            @RequestBody DesbloqueioRequest desbloqueioRequest,
            @Parameter(hidden = true)
            @AuthenticationPrincipal UsuarioDTO usuarioLogado);
}