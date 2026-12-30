package br.com.arautoapi.controller.portaria;

import br.com.arautoapi.exceptions.dto.ErrorResponse;
import br.com.arautoapi.model.dto.portaria.PainelPortariaResponse;
import br.com.arautoapi.model.dto.portaria.ResumoPortariaResponse;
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

@Tag(name = "Portaria", description = "Endpoints relacionados à tela da Portaria")
public interface PortariaDocs {

    @GetMapping("/painel")
    @Operation(
            summary = "Busca o painel da Portaria",
            description = "Retorna as autorizações e as entradas de hoje, os recados em aberto, com os não lidos primeiro, e as encomendas pendentes.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Painel retornado com sucesso!"),
            @ApiResponse(
                    responseCode = "401",
                    description = "Não há sessão aberta!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<PainelPortariaResponse> buscarPainel(
            @Parameter(hidden = true)
            @AuthenticationPrincipal UsuarioDTO usuarioLogado);

    @GetMapping("/resumo")
    @Operation(
            summary = "Busca os números do menu e do sino",
            description = "Retorna os totais que aparecem em todas as telas e quem está na portaria.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Resumo retornado com sucesso!"),
            @ApiResponse(
                    responseCode = "401",
                    description = "Não há sessão aberta!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<ResumoPortariaResponse> buscarResumo(
            @Parameter(hidden = true)
            @AuthenticationPrincipal UsuarioDTO usuarioLogado);
}