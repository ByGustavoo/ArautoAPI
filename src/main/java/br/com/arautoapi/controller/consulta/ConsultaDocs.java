package br.com.arautoapi.controller.consulta;

import br.com.arautoapi.exceptions.dto.ErrorResponse;
import br.com.arautoapi.model.dto.consulta.ConsultaResponse;
import br.com.arautoapi.model.dto.consulta.PessoaConsultadaResponse;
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

@Tag(name = "Consultas", description = "Endpoints relacionados à busca de pessoas")
public interface ConsultaDocs {

    @GetMapping
    @Operation(
            summary = "Busca pessoas por nome ou placa",
            description = "Procura em visitantes, entregadores e moradores. Sem resultado exato, retorna os nomes parecidos.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Busca feita com sucesso!"),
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
    ResponseEntity<ConsultaResponse> buscarConsulta(
            @Parameter(description = "Nome, parte do nome ou placa")
            @RequestParam String busca);

    @GetMapping("/pessoa")
    @Operation(
            summary = "Busca um visitante pelo nome inteiro",
            description = "Procura só em visitantes e entregadores, nunca em moradores.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Pessoa retornada com sucesso!"),
            @ApiResponse(
                    responseCode = "204",
                    description = "Ninguém tem esse nome!",
                    content = @Content),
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
    ResponseEntity<PessoaConsultadaResponse> buscarPessoa(@RequestParam String nome);
}