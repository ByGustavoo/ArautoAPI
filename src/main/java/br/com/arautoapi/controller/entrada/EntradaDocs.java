package br.com.arautoapi.controller.entrada;

import br.com.arautoapi.exceptions.dto.ErrorResponse;
import br.com.arautoapi.model.dto.consulta.VisitaResponse;
import br.com.arautoapi.model.dto.entrada.EntradaNegadaRequest;
import br.com.arautoapi.model.dto.entrada.EntradaRequest;
import br.com.arautoapi.model.dto.entrada.EntradasDoDiaResponse;
import br.com.arautoapi.model.dto.entrada.RegistroDeEntradaResponse;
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
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.UUID;

@Tag(name = "Entradas", description = "Endpoints relacionados às entradas")
public interface EntradaDocs {

    @GetMapping
    @Operation(
            summary = "Busca as entradas de um dia",
            description = "Retorna as registradas, negadas e anuladas, da mais nova para a mais antiga.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Entradas retornadas com sucesso!"),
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
    ResponseEntity<EntradasDoDiaResponse> buscarEntradas(
            @Parameter(description = "Dia, como 2026-12-30")
            @RequestParam LocalDate dia);

    @PostMapping
    @Operation(
            summary = "Registra uma entrada",
            description = "A placa bloqueada nunca entra, e o erro leva o bloqueio junto. O nome igual ao de um bloqueado não impede.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Entrada registrada com sucesso!"),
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
                    description = "A unidade não existe mais!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "409",
                    description = "A placa está bloqueada, ou a autorização não vale mais!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<VisitaResponse> salvarEntrada(
            @RequestBody EntradaRequest entradaRequest,
            @Parameter(hidden = true)
            @AuthenticationPrincipal UsuarioDTO usuarioLogado);

    @PostMapping("/negadas")
    @Operation(
            summary = "Registra uma entrada negada",
            description = "O bloqueio não impede: é assim que a tentativa de um bloqueado fica registrada. A unidade e o motivo podem ser nulos.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Entrada negada registrada com sucesso!"),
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
                    description = "A unidade não existe mais!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<VisitaResponse> salvarEntradaNegada(
            @RequestBody EntradaNegadaRequest entradaNegadaRequest,
            @Parameter(hidden = true)
            @AuthenticationPrincipal UsuarioDTO usuarioLogado);

    @PostMapping("/{id}/anulacao")
    @Operation(
            summary = "Anula uma entrada registrada por engano",
            description = "O síndico anula qualquer uma. O porteiro, só a que ele mesmo registrou, em até 10 minutos.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Entrada anulada com sucesso!"),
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
                    description = "Só quem registrou ou o síndico pode anular esta entrada!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "404",
                    description = "A entrada não existe!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "409",
                    description = "A entrada não está registrada, ou o prazo de 10 minutos acabou!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<RegistroDeEntradaResponse> salvarAnulacao(
            @PathVariable UUID id,
            @Parameter(hidden = true)
            @AuthenticationPrincipal UsuarioDTO usuarioLogado);
}