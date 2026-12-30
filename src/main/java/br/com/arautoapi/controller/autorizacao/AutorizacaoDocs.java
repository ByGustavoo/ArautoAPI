package br.com.arautoapi.controller.autorizacao;

import br.com.arautoapi.exceptions.dto.ErrorResponse;
import br.com.arautoapi.model.dto.autorizacao.AutorizacaoRequest;
import br.com.arautoapi.model.dto.autorizacao.AutorizacaoResponse;
import br.com.arautoapi.model.dto.consulta.PessoaConsultadaResponse;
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
import java.util.UUID;

@Tag(name = "Autorizações", description = "Endpoints relacionados às autorizações de entrada")
public interface AutorizacaoDocs {

    @GetMapping
    @Operation(
            summary = "Lista as autorizações",
            description = "Retorna as que não terminaram nem foram canceladas, inclusive as que começam no futuro, da mais nova para a mais antiga.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Autorizações retornadas com sucesso!"),
            @ApiResponse(
                    responseCode = "401",
                    description = "Não há sessão aberta!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<List<AutorizacaoResponse>> listarAutorizacoes();

    @GetMapping("/esperados")
    @Operation(
            summary = "Lista quem é esperado hoje",
            description = "Retorna as autorizações que valem hoje e em que a pessoa ainda não entrou.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Autorizações retornadas com sucesso!"),
            @ApiResponse(
                    responseCode = "401",
                    description = "Não há sessão aberta!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<List<AutorizacaoResponse>> listarEsperados();

    @GetMapping("/{id}/pessoa")
    @Operation(
            summary = "Busca a pessoa de uma autorização",
            description = "Usado quando a pessoa esperada chega. Sem autorização que ainda valha, retorna 204.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Pessoa retornada com sucesso!"),
            @ApiResponse(
                    responseCode = "204",
                    description = "A autorização não existe mais!",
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
    ResponseEntity<PessoaConsultadaResponse> buscarPessoaAutorizada(@PathVariable UUID id);

    @PostMapping
    @Operation(
            summary = "Autoriza uma pessoa",
            description = "A mesma pessoa pode ter mais de uma autorização. Só a placa bloqueada impede; o nome igual ao de um bloqueado, não.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Autorização registrada com sucesso!"),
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
                    description = "A placa está bloqueada!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<AutorizacaoResponse> salvarAutorizacao(
            @RequestBody AutorizacaoRequest autorizacaoRequest,
            @Parameter(hidden = true)
            @AuthenticationPrincipal UsuarioDTO usuarioLogado);

    @PutMapping("/{id}")
    @Operation(
            summary = "Edita uma autorização",
            description = "Porteiro e síndico editam qualquer uma. As entradas que já usaram a autorização guardam a validade que valia na hora.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Autorização atualizada com sucesso!"),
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
                    description = "A autorização ou a unidade não existe mais!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "409",
                    description = "A placa está bloqueada!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<AutorizacaoResponse> atualizarAutorizacao(
            @PathVariable UUID id,
            @RequestBody AutorizacaoRequest autorizacaoRequest,
            @Parameter(hidden = true)
            @AuthenticationPrincipal UsuarioDTO usuarioLogado);

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Cancela uma autorização",
            description = "A autorização some das listas, mas continua no histórico da unidade.")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Autorização cancelada com sucesso!"),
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
                    description = "A autorização não existe mais!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do servidor!",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<Void> deletarAutorizacao(
            @PathVariable UUID id,
            @Parameter(hidden = true)
            @AuthenticationPrincipal UsuarioDTO usuarioLogado);
}