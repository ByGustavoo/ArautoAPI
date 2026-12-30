package br.com.arautoapi.controller.unidade;

import br.com.arautoapi.exceptions.dto.ErrorResponse;
import br.com.arautoapi.model.dto.unidade.UnidadeResponse;
import br.com.arautoapi.model.dto.unidade.VeiculoRequest;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.UUID;

@Tag(name = "Veículos", description = "Endpoints relacionados aos veículos de uma unidade")
public interface VeiculoDocs {

    @PostMapping
    @Operation(
            summary = "Adiciona um veículo",
            description = "A placa não pode estar em nenhuma unidade nem bloqueada.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Veículo adicionado com sucesso!"),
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
                    description = "A unidade não existe mais!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "409",
                    description = "A placa já está em uma unidade, ou está bloqueada!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<UnidadeResponse> salvarVeiculo(
            @Parameter(description = "Chave da unidade, como b-304 ou casa-08")
            @PathVariable String chave,
            @RequestBody VeiculoRequest veiculoRequest,
            @Parameter(hidden = true)
            @AuthenticationPrincipal UsuarioDTO usuarioLogado);

    @PutMapping("/{id}")
    @Operation(
            summary = "Edita um veículo",
            description = "A placa só é conferida quando muda.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Veículo atualizado com sucesso!"),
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
                    description = "A unidade não existe mais, ou o veículo não está mais nela!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "409",
                    description = "A placa já está em uma unidade, ou está bloqueada!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<UnidadeResponse> atualizarVeiculo(
            @Parameter(description = "Chave da unidade, como b-304 ou casa-08")
            @PathVariable String chave,
            @PathVariable UUID id,
            @RequestBody VeiculoRequest veiculoRequest,
            @Parameter(hidden = true)
            @AuthenticationPrincipal UsuarioDTO usuarioLogado);

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Remove um veículo",
            description = "Apaga o veículo da unidade.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Veículo removido com sucesso!"),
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
                    description = "A unidade não existe mais, ou o veículo não está mais nela!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<Void> deletarVeiculo(
            @Parameter(description = "Chave da unidade, como b-304 ou casa-08")
            @PathVariable String chave,
            @PathVariable UUID id,
            @Parameter(hidden = true)
            @AuthenticationPrincipal UsuarioDTO usuarioLogado);
}