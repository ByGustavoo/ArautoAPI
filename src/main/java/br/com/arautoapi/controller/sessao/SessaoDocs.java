package br.com.arautoapi.controller.sessao;

import br.com.arautoapi.config.SessaoFilter;
import br.com.arautoapi.exceptions.dto.ErrorResponseDTO;
import br.com.arautoapi.model.dto.sessao.LoginRequestDTO;
import br.com.arautoapi.model.dto.sessao.LoginResponseDTO;
import br.com.arautoapi.model.dto.sessao.NovaSenhaRequestDTO;
import br.com.arautoapi.model.dto.usuario.UsuarioResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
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

@Tag(name = "Sessão", description = "Endpoints relacionados a entrar e sair do sistema")
public interface SessaoDocs {

    @GetMapping
    @Operation(
            summary = "Busca quem está com a sessão aberta",
            description = """
                    Retorna os dados de quem entrou, ou nenhum conteúdo quando não há sessão.

                    A sessão do porteiro acaba 12 horas depois do Login, e a do síndico, depois de 30 minutos \
                    sem uso. Com o cabeçalho X-Atualizacao-Automatica igual a true, a chamada não conta como uso.""")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Sessão retornada com sucesso!"),
            @ApiResponse(
                    responseCode = "204",
                    description = "Nenhuma sessão aberta!",
                    content = @Content),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    ResponseEntity<UsuarioResponseDTO> buscarSessao(
            @Parameter(hidden = true)
            @AuthenticationPrincipal UsuarioResponseDTO usuario);

    @PostMapping
    @Operation(
            summary = "Entra no sistema",
            description = """
                    Confere o usuário e a senha e abre a sessão num cookie HttpOnly.

                    Com a senha provisória, a sessão não abre: a resposta traz senhaProvisoria verdadeiro, e a \
                    pessoa precisa criar a própria senha. Depois de 5 erros seguidos, o usuário espera 5 minutos.""")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Login feito com sucesso!"),
            @ApiResponse(
                    responseCode = "401",
                    description = "Usuário ou senha incorretos!",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(
                    responseCode = "429",
                    description = "Muitas tentativas seguidas!",
                    headers = @Header(name = "Retry-After", description = "Segundos até poder tentar de novo"),
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    ResponseEntity<LoginResponseDTO> salvarSessao(@RequestBody LoginRequestDTO loginRequestDTO);

    @PostMapping("/senha")
    @Operation(
            summary = "Troca a senha provisória",
            description = "Confere a senha provisória, grava a senha criada pela pessoa e abre a sessão.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Senha criada com sucesso!"),
            @ApiResponse(
                    responseCode = "401",
                    description = "Usuário ou senha incorretos!",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(
                    responseCode = "409",
                    description = "A senha provisória já foi trocada!",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(
                    responseCode = "422",
                    description = "A nova senha é igual à provisória!",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(
                    responseCode = "429",
                    description = "Muitas tentativas seguidas!",
                    headers = @Header(name = "Retry-After", description = "Segundos até poder tentar de novo"),
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    ResponseEntity<LoginResponseDTO> salvarSenha(@RequestBody NovaSenhaRequestDTO novaSenhaRequestDTO);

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
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    ResponseEntity<Void> deletarSessao(
            @Parameter(hidden = true)
            @CookieValue(name = SessaoFilter.COOKIE, required = false) String token);
}