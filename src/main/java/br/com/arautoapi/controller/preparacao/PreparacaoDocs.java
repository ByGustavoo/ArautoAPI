package br.com.arautoapi.controller.preparacao;

import br.com.arautoapi.exceptions.dto.ErrorResponse;
import br.com.arautoapi.model.dto.preparacao.PreparacaoRequest;
import br.com.arautoapi.model.dto.sessao.SessaoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@Tag(name = "Preparação", description = "Endpoint da primeira vez que o sistema é aberto")
public interface PreparacaoDocs {

    @PostMapping
    @Operation(
            summary = "Prepara o sistema",
            description = """
                    Cadastra o condomínio, os síndicos e os porteiros. Só funciona uma vez.
                    Ninguém entra nem assume a portaria: depois, cada pessoa toca no próprio nome.""")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Sistema preparado com sucesso!"),
            @ApiResponse(
                    responseCode = "409",
                    description = "O sistema já foi preparado, ou há um nome repetido!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "422",
                    description = "Falta um síndico ou um porteiro!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<SessaoResponse> salvarPreparacao(@RequestBody PreparacaoRequest preparacaoRequest);
}