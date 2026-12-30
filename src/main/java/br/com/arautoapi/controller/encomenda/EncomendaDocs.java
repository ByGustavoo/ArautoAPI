package br.com.arautoapi.controller.encomenda;

import br.com.arautoapi.exceptions.dto.ErrorResponse;
import br.com.arautoapi.model.dto.encomenda.EncomendaRequest;
import br.com.arautoapi.model.dto.encomenda.EncomendaResponse;
import br.com.arautoapi.model.dto.encomenda.EncomendasResponse;
import br.com.arautoapi.model.dto.encomenda.RetiradaRequest;
import br.com.arautoapi.model.dto.encomenda.RetiradaResponse;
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

import java.util.UUID;

@Tag(name = "Encomendas", description = "Endpoints relacionados às encomendas")
public interface EncomendaDocs {

    @GetMapping
    @Operation(
            summary = "Lista as encomendas",
            description = "Retorna todas as pendentes e as retiradas dos últimos 30 dias.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Encomendas retornadas com sucesso!"),
            @ApiResponse(
                    responseCode = "401",
                    description = "Não há sessão aberta!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<EncomendasResponse> listarEncomendas();

    @PostMapping
    @Operation(
            summary = "Registra a chegada de uma encomenda",
            description = "Vários volumes são uma encomenda só e são retirados juntos.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Encomenda registrada com sucesso!"),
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
    ResponseEntity<EncomendaResponse> salvarEncomenda(
            @RequestBody EncomendaRequest encomendaRequest,
            @Parameter(hidden = true)
            @AuthenticationPrincipal UsuarioDTO usuarioLogado);

    @PostMapping("/{id}/retirada")
    @Operation(
            summary = "Registra a retirada de uma encomenda",
            description = "Quem retira pode não ser morador. Não dá para desfazer, e só a primeira retirada vale.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Retirada registrada com sucesso!"),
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
                    description = "A encomenda não existe!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "409",
                    description = "A encomenda não está mais pendente!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<RetiradaResponse> salvarRetirada(
            @PathVariable UUID id,
            @RequestBody RetiradaRequest retiradaRequest,
            @Parameter(hidden = true)
            @AuthenticationPrincipal UsuarioDTO usuarioLogado);
}