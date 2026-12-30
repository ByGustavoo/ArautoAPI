package br.com.arautoapi.controller.turno;

import br.com.arautoapi.config.SessaoCookie;
import br.com.arautoapi.exceptions.dto.ErrorResponse;
import br.com.arautoapi.model.dto.turno.PassagemDeTurnoResponse;
import br.com.arautoapi.model.dto.turno.TurnoRequest;
import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import br.com.arautoapi.model.dto.usuario.UsuarioResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Tag(name = "Turnos", description = "Endpoints relacionados à passagem do turno")
public interface TurnoDocs {

    @GetMapping("/atual")
    @Operation(
            summary = "Busca a tela de Recados",
            description = "Retorna quem está na portaria, quem pode assumir, os números do turno e os recados. Sem ninguém na portaria, conta desde a meia-noite.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Turno retornado com sucesso!"),
            @ApiResponse(
                    responseCode = "401",
                    description = "Não há sessão aberta!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<PassagemDeTurnoResponse> buscarTurnoAtual(
            @Parameter(hidden = true)
            @AuthenticationPrincipal UsuarioDTO usuarioLogado);

    @PostMapping
    @Operation(
            summary = "Passa o turno",
            description = "Só quem está na portaria passa. A sessão de quem passou é encerrada, e a resposta traz o cookie de quem assumiu.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Turno passado com sucesso!"),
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
                    description = "Só quem está na portaria pode passar o turno!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "409",
                    description = "Escolha um porteiro que possa entrar!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<UsuarioResponse> salvarTurno(
            @RequestBody TurnoRequest turnoRequest,
            @Parameter(hidden = true)
            @CookieValue(SessaoCookie.NOME) String token,
            @Parameter(hidden = true)
            @AuthenticationPrincipal UsuarioDTO usuarioLogado);
}