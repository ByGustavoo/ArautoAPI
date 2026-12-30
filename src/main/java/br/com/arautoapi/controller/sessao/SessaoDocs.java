package br.com.arautoapi.controller.sessao;

import br.com.arautoapi.config.SessaoFilter;
import br.com.arautoapi.exceptions.dto.ErrorResponse;
import br.com.arautoapi.model.dto.sessao.SessaoRequest;
import br.com.arautoapi.model.dto.sessao.SessaoResponse;
import br.com.arautoapi.model.dto.usuario.QuemPodeEntrarResponse;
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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@Tag(name = "Sessão", description = "Endpoints relacionados a entrar e sair do sistema")
public interface SessaoDocs {

    @GetMapping
    @Operation(
            summary = "Busca a situação do sistema",
            description = """
                    Diz se o sistema já foi preparado e quem está com a sessão aberta. É a primeira chamada da página \
                    e cria o cookie XSRF-TOKEN, exigido em tudo que grava.
                    A sessão do porteiro acaba 12 horas depois de entrar, e a do síndico, depois de 30 minutos \
                    sem uso. Com o cabeçalho X-Atualizacao-Automatica igual a true, a chamada não conta como uso.""")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Situação retornada com sucesso!"),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<SessaoResponse> buscarSessao(
            @Parameter(hidden = true)
            @AuthenticationPrincipal UsuarioDTO usuarioDTO);

    @GetMapping("/usuarios")
    @Operation(
            summary = "Lista quem pode entrar",
            description = "Retorna os usuários ativos, na ordem de cadastro, para a pessoa tocar no próprio nome.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista retornada com sucesso!"),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<List<QuemPodeEntrarResponse>> listarQuemPodeEntrar();

    @PostMapping
    @Operation(
            summary = "Entra no sistema",
            description = """
                    Abre a sessão num cookie HttpOnly, sem pedir senha.
                    O porteiro que entra assume a portaria, a não ser que já esteja nela. O síndico não muda o turno.""")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Sessão aberta com sucesso!"),
            @ApiResponse(
                    responseCode = "409",
                    description = "A pessoa não pode mais entrar!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<UsuarioResponse> salvarSessao(@RequestBody SessaoRequest sessaoRequest);

    @DeleteMapping
    @Operation(
            summary = "Sai do sistema",
            description = "Encerra a sessão no servidor e apaga o cookie. Sem sessão aberta, não faz nada.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Sessão encerrada com sucesso!"),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<Void> deletarSessao(
            @Parameter(hidden = true)
            @CookieValue(name = SessaoFilter.COOKIE, required = false) String token);
}