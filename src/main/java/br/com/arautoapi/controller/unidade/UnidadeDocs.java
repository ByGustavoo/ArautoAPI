package br.com.arautoapi.controller.unidade;

import br.com.arautoapi.exceptions.dto.ErrorResponse;
import br.com.arautoapi.model.dto.unidade.AtualizarUnidadeRequest;
import br.com.arautoapi.model.dto.unidade.PaginaDaUnidadeResponse;
import br.com.arautoapi.model.dto.unidade.UnidadeDaListaResponse;
import br.com.arautoapi.model.dto.unidade.UnidadeRequest;
import br.com.arautoapi.model.dto.unidade.UnidadeResponse;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@Tag(name = "Unidades", description = "Endpoints relacionados às unidades")
public interface UnidadeDocs {

    @GetMapping
    @Operation(
            summary = "Lista as unidades",
            description = """
                    Retorna todas de uma vez, com moradores, veículos, vagas e encomendas pendentes.
                    Os apartamentos vêm primeiro, por bloco e número, e depois as casas.""")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Unidades retornadas com sucesso!"),
            @ApiResponse(
                    responseCode = "401",
                    description = "Não há sessão aberta!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<List<UnidadeDaListaResponse>> listarUnidades();

    @GetMapping("/{chave}")
    @Operation(
            summary = "Busca a página de uma unidade",
            description = "Retorna a unidade com todas as entradas e encomendas dela, e diz se ela pode ser excluída.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Unidade retornada com sucesso!"),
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
    ResponseEntity<PaginaDaUnidadeResponse> buscarUnidade(
            @Parameter(description = "Chave da unidade, como b-304 ou casa-08")
            @PathVariable String chave);

    @PostMapping
    @Operation(
            summary = "Cadastra uma unidade",
            description = "Cadastra o apartamento ou a casa e, se vier, o titular como primeiro morador. Vaga repetida em outra unidade é aceita.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Unidade cadastrada com sucesso!"),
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
                    description = "A unidade ou o ramal já existe!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<UnidadeResponse> salvarUnidade(
            @RequestBody UnidadeRequest unidadeRequest,
            @Parameter(hidden = true)
            @AuthenticationPrincipal UsuarioDTO usuarioLogado);

    @PutMapping("/{chave}")
    @Operation(
            summary = "Edita o ramal e as vagas",
            description = "A lista de vagas toma o lugar da anterior. Bloco e número não mudam.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Unidade atualizada com sucesso!"),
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
                    description = "O ramal já é de outra unidade!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<UnidadeResponse> atualizarUnidade(
            @Parameter(description = "Chave da unidade, como b-304 ou casa-08")
            @PathVariable String chave,
            @RequestBody AtualizarUnidadeRequest atualizarUnidadeRequest,
            @Parameter(hidden = true)
            @AuthenticationPrincipal UsuarioDTO usuarioLogado);

    @DeleteMapping("/{chave}")
    @Operation(
            summary = "Exclui uma unidade",
            description = "Só exclui a unidade sem morador, veículo, entrada, encomenda nem autorização, inclusive cancelada.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Unidade excluída com sucesso!"),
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
                    description = "A unidade tem moradores, veículos ou histórico!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<Void> deletarUnidade(
            @Parameter(description = "Chave da unidade, como b-304 ou casa-08")
            @PathVariable String chave,
            @Parameter(hidden = true)
            @AuthenticationPrincipal UsuarioDTO usuarioLogado);
}