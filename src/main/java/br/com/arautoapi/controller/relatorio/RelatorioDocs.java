package br.com.arautoapi.controller.relatorio;

import br.com.arautoapi.exceptions.dto.ErrorResponse;
import br.com.arautoapi.model.dto.relatorio.RelatorioResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Tag(name = "Relatórios", description = "Endpoints relacionados aos relatórios do síndico")
public interface RelatorioDocs {

    @GetMapping
    @Operation(
            summary = "Busca os relatórios",
            description = "Só o síndico vê. São as mesmas contas do Dashboard, com todas as unidades que tiveram movimento.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Dados retornados com sucesso!"),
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
    ResponseEntity<RelatorioResponse> buscarRelatorio(
            @Parameter(description = "Primeiro dia, como 2026-12-01")
            @RequestParam LocalDate inicio,
            @Parameter(description = "Último dia, como 2026-12-30")
            @RequestParam LocalDate fim);
}