package br.com.arautoapi.exceptions.handler;

import br.com.arautoapi.exceptions.AutorizacaoNaoEncontradaException;
import br.com.arautoapi.exceptions.AutorizacaoVencidaException;
import br.com.arautoapi.exceptions.BloqueioNaoEncontradoException;
import br.com.arautoapi.exceptions.BloqueioRepetidoException;
import br.com.arautoapi.exceptions.EncomendaJaRetiradaException;
import br.com.arautoapi.exceptions.EncomendaNaoEncontradaException;
import br.com.arautoapi.exceptions.EntradaBloqueadaException;
import br.com.arautoapi.exceptions.EntradaNaoEncontradaException;
import br.com.arautoapi.exceptions.EntradaNaoRegistradaException;
import br.com.arautoapi.exceptions.MoradorNaoEncontradoException;
import br.com.arautoapi.exceptions.MoradorRepetidoException;
import br.com.arautoapi.exceptions.NomeRepetidoException;
import br.com.arautoapi.exceptions.PermissaoNegadaException;
import br.com.arautoapi.exceptions.PlacaBloqueadaException;
import br.com.arautoapi.exceptions.PlacaRepetidaException;
import br.com.arautoapi.exceptions.PorteiroInvalidoException;
import br.com.arautoapi.exceptions.PrazoDeAnulacaoEncerradoException;
import br.com.arautoapi.exceptions.PreparacaoIncompletaException;
import br.com.arautoapi.exceptions.ProprioUsuarioException;
import br.com.arautoapi.exceptions.RamalRepetidoException;
import br.com.arautoapi.exceptions.RecadoNaoEncontradoException;
import br.com.arautoapi.exceptions.SistemaJaPreparadoException;
import br.com.arautoapi.exceptions.TitularObrigatorioException;
import br.com.arautoapi.exceptions.UnidadeComHistoricoException;
import br.com.arautoapi.exceptions.UnidadeNaoEncontradaException;
import br.com.arautoapi.exceptions.UnidadeRepetidaException;
import br.com.arautoapi.exceptions.UsuarioDesativadoException;
import br.com.arautoapi.exceptions.UsuarioJaAtivoException;
import br.com.arautoapi.exceptions.UsuarioNaoEncontradoException;
import br.com.arautoapi.exceptions.UsuarioSemAcessoException;
import br.com.arautoapi.exceptions.VeiculoNaoEncontradoException;
import br.com.arautoapi.exceptions.dto.EntradaBloqueadaResponse;
import br.com.arautoapi.exceptions.dto.ErrorResponse;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Log4j2
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final ObjectMapper objectMapper;

    @Override
    public void commence(HttpServletRequest pHttpServletRequest, HttpServletResponse pHttpServletResponse, AuthenticationException ex) throws IOException {

        var response = new ErrorResponse(
                HttpStatus.UNAUTHORIZED.value(),
                "Sessão não Encontrada!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/sessao-nao-encontrada",
                "Entre no sistema para continuar!");

        escrever(response, pHttpServletResponse);
    }

    @Override
    public void handle(HttpServletRequest pHttpServletRequest, HttpServletResponse pHttpServletResponse, AccessDeniedException ex) throws IOException {

        log.warn("Acesso negado em {}", pHttpServletRequest.getRequestURI());

        var response = new ErrorResponse(
                HttpStatus.FORBIDDEN.value(),
                "Acesso Negado!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/acesso-negado",
                "Você não tem permissão para fazer isso!");

        escrever(response, pHttpServletResponse);
    }

    public void recusarRede(HttpServletRequest pHttpServletRequest, HttpServletResponse pHttpServletResponse) throws IOException {
        log.warn("Endereço fora da rede permitida: {}", pHttpServletRequest.getRemoteAddr());

        var response = new ErrorResponse(
                HttpStatus.FORBIDDEN.value(),
                "Computador não Permitido!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/computador-nao-permitido",
                "Este computador não pode abrir o sistema!");

        escrever(response, pHttpServletResponse);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "Parâmetros Inválidos!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/invalid-parameter",
                "O valor informado em '" + ex.getFieldErrors().getFirst().getField() + "' está em um formato inválido!");

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadableException(HttpMessageNotReadableException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "Requisição Inválida!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/unreadable-message",
                "O corpo da requisição está malformado ou tem um valor em formato inválido!");

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingServletRequestParameterException(MissingServletRequestParameterException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "Parâmetros Inválidos!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/invalid-parameter",
                "Informe '" + ex.getParameterName() + "' no endereço!");

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "Parâmetros Inválidos!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/invalid-parameter",
                "O valor informado em '" + ex.getName() + "' está em um formato inválido!");

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(IllegalArgumentException ex, HttpServletRequest pHttpServletRequest) {

        log.warn("Argumento inválido em {}", pHttpServletRequest.getRequestURI(), ex);

        var response = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "Requisição Inválida!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/illegal-argument",
                "A requisição contém dados inválidos!");

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(PermissaoNegadaException.class)
    public ResponseEntity<ErrorResponse> handlePermissaoNegadaException(PermissaoNegadaException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.FORBIDDEN.value(),
                "Permissão Negada!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/permissao-negada",
                ex.getMessage());

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleEntityNotFoundException(EntityNotFoundException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "Registro não encontrado!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/entity-not-found",
                "Não foi possível localizar um registro com o ID informado!");

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResourceFoundException(NoResourceFoundException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "Recurso não encontrado!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/resource-not-found",
                "O endpoint informado não existe!");

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(UsuarioNaoEncontradoException.class)
    public ResponseEntity<ErrorResponse> handleUsuarioNaoEncontradoException(UsuarioNaoEncontradoException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "Usuário não Encontrado!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/usuario-nao-encontrado",
                ex.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(UnidadeNaoEncontradaException.class)
    public ResponseEntity<ErrorResponse> handleUnidadeNaoEncontradaException(UnidadeNaoEncontradaException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "Unidade não Encontrada!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/unidade-nao-encontrada",
                ex.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(MoradorNaoEncontradoException.class)
    public ResponseEntity<ErrorResponse> handleMoradorNaoEncontradoException(MoradorNaoEncontradoException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "Morador não Encontrado!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/morador-nao-encontrado",
                ex.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(VeiculoNaoEncontradoException.class)
    public ResponseEntity<ErrorResponse> handleVeiculoNaoEncontradoException(VeiculoNaoEncontradoException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "Veículo não Encontrado!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/veiculo-nao-encontrado",
                ex.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(AutorizacaoNaoEncontradaException.class)
    public ResponseEntity<ErrorResponse> handleAutorizacaoNaoEncontradaException(AutorizacaoNaoEncontradaException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "Autorização Não Encontrada!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/autorizacao-nao-encontrada",
                ex.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(BloqueioNaoEncontradoException.class)
    public ResponseEntity<ErrorResponse> handleBloqueioNaoEncontradoException(BloqueioNaoEncontradoException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "Bloqueio Não Encontrado!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/bloqueio-nao-encontrado",
                ex.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(EntradaNaoEncontradaException.class)
    public ResponseEntity<ErrorResponse> handleEntradaNaoEncontradaException(EntradaNaoEncontradaException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "Entrada Não Encontrada!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/entrada-nao-encontrada",
                ex.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(EncomendaNaoEncontradaException.class)
    public ResponseEntity<ErrorResponse> handleEncomendaNaoEncontradaException(EncomendaNaoEncontradaException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "Encomenda Não Encontrada!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/encomenda-nao-encontrada",
                ex.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(RecadoNaoEncontradoException.class)
    public ResponseEntity<ErrorResponse> handleRecadoNaoEncontradoException(RecadoNaoEncontradoException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "Recado Não Encontrado!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/recado-nao-encontrado",
                ex.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleHttpRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.METHOD_NOT_ALLOWED.value(),
                "Método não permitido!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/method-not-allowed",
                "O endpoint informado não aceita este método!");

        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(response);
    }

    @ExceptionHandler(NomeRepetidoException.class)
    public ResponseEntity<ErrorResponse> handleNomeRepetidoException(NomeRepetidoException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "Nome Repetido!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/nome-repetido",
                ex.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(UsuarioSemAcessoException.class)
    public ResponseEntity<ErrorResponse> handleUsuarioSemAcessoException(UsuarioSemAcessoException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "Usuário sem Acesso!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/usuario-sem-acesso",
                ex.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(SistemaJaPreparadoException.class)
    public ResponseEntity<ErrorResponse> handleSistemaJaPreparadoException(SistemaJaPreparadoException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "Sistema já Preparado!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/sistema-ja-preparado",
                ex.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(UsuarioDesativadoException.class)
    public ResponseEntity<ErrorResponse> handleUsuarioDesativadoException(UsuarioDesativadoException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "Usuário Desativado!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/usuario-desativado",
                ex.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(UsuarioJaAtivoException.class)
    public ResponseEntity<ErrorResponse> handleUsuarioJaAtivoException(UsuarioJaAtivoException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "Usuário já Ativo!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/usuario-ja-ativo",
                ex.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(UnidadeRepetidaException.class)
    public ResponseEntity<ErrorResponse> handleUnidadeRepetidaException(UnidadeRepetidaException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "Unidade Repetida!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/unidade-repetida",
                ex.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(RamalRepetidoException.class)
    public ResponseEntity<ErrorResponse> handleRamalRepetidoException(RamalRepetidoException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "Ramal Repetido!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/ramal-repetido",
                ex.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(UnidadeComHistoricoException.class)
    public ResponseEntity<ErrorResponse> handleUnidadeComHistoricoException(UnidadeComHistoricoException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "Unidade em Uso!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/unidade-com-historico",
                ex.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(MoradorRepetidoException.class)
    public ResponseEntity<ErrorResponse> handleMoradorRepetidoException(MoradorRepetidoException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "Morador Repetido!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/morador-repetido",
                ex.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(PlacaRepetidaException.class)
    public ResponseEntity<ErrorResponse> handlePlacaRepetidaException(PlacaRepetidaException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "Placa Repetida!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/placa-repetida",
                ex.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(PlacaBloqueadaException.class)
    public ResponseEntity<ErrorResponse> handlePlacaBloqueadaException(PlacaBloqueadaException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "Placa Bloqueada!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/placa-bloqueada",
                ex.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(BloqueioRepetidoException.class)
    public ResponseEntity<ErrorResponse> handleBloqueioRepetidoException(BloqueioRepetidoException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "Bloqueio Repetido!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/bloqueio-repetido",
                ex.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(EntradaBloqueadaException.class)
    public ResponseEntity<EntradaBloqueadaResponse> handleEntradaBloqueadaException(EntradaBloqueadaException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "Entrada Bloqueada!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/entrada-bloqueada",
                ex.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(new EntradaBloqueadaResponse(response, ex.getBloqueio()));
    }

    @ExceptionHandler(AutorizacaoVencidaException.class)
    public ResponseEntity<ErrorResponse> handleAutorizacaoVencidaException(AutorizacaoVencidaException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "Autorização Vencida!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/autorizacao-vencida",
                ex.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(EntradaNaoRegistradaException.class)
    public ResponseEntity<ErrorResponse> handleEntradaNaoRegistradaException(EntradaNaoRegistradaException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "Entrada Não Registrada!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/entrada-nao-registrada",
                ex.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(PrazoDeAnulacaoEncerradoException.class)
    public ResponseEntity<ErrorResponse> handlePrazoDeAnulacaoEncerradoException(PrazoDeAnulacaoEncerradoException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "Prazo de Anulação Encerrado!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/prazo-de-anulacao-encerrado",
                ex.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(EncomendaJaRetiradaException.class)
    public ResponseEntity<ErrorResponse> handleEncomendaJaRetiradaException(EncomendaJaRetiradaException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "Encomenda Já Retirada!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/encomenda-ja-retirada",
                ex.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(PorteiroInvalidoException.class)
    public ResponseEntity<ErrorResponse> handlePorteiroInvalidoException(PorteiroInvalidoException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "Porteiro Inválido!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/porteiro-invalido",
                ex.getMessage());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolationException(DataIntegrityViolationException ex, HttpServletRequest pHttpServletRequest) {

        log.warn("Conflito de integridade em {} - Restrição: {}", pHttpServletRequest.getRequestURI(), buscarRestricao(ex));

        var response = new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                "Conflito de Dados!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/data-integrity-violation",
                "A operação conflita com dados já gravados!");

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleHttpMediaTypeNotSupportedException(HttpMediaTypeNotSupportedException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.UNSUPPORTED_MEDIA_TYPE.value(),
                "Formato não Suportado!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/unsupported-media-type",
                "O corpo da requisição precisa ser JSON!");

        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE).body(response);
    }

    @ExceptionHandler(PreparacaoIncompletaException.class)
    public ResponseEntity<ErrorResponse> handlePreparacaoIncompletaException(PreparacaoIncompletaException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.UNPROCESSABLE_CONTENT.value(),
                "Preparação Incompleta!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/preparacao-incompleta",
                ex.getMessage());

        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).body(response);
    }

    @ExceptionHandler(ProprioUsuarioException.class)
    public ResponseEntity<ErrorResponse> handleProprioUsuarioException(ProprioUsuarioException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.UNPROCESSABLE_CONTENT.value(),
                "Mudança não Permitida!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/proprio-usuario",
                ex.getMessage());

        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).body(response);
    }

    @ExceptionHandler(TitularObrigatorioException.class)
    public ResponseEntity<ErrorResponse> handleTitularObrigatorioException(TitularObrigatorioException ex, HttpServletRequest pHttpServletRequest) {

        var response = new ErrorResponse(
                HttpStatus.UNPROCESSABLE_CONTENT.value(),
                "Titular Obrigatório!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/titular-obrigatorio",
                ex.getMessage());

        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleInternalServerErrorException(Exception ex, HttpServletRequest pHttpServletRequest) {

        log.error("Erro inesperado em {}", pHttpServletRequest.getRequestURI(), ex);

        var response = new ErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Erro Interno no Servidor!",
                pHttpServletRequest.getRequestURI(),
                "/ArautoAPI/problems/internal-server-error",
                "Ocorreu um erro inesperado no servidor!");

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    private String buscarRestricao(DataIntegrityViolationException ex) {
        return ex.getCause() instanceof ConstraintViolationException violacao
                ? violacao.getConstraintName()
                : ex.getClass().getSimpleName();
    }

    private void escrever(ErrorResponse response, HttpServletResponse pHttpServletResponse) throws IOException {
        pHttpServletResponse.setStatus(response.status());
        pHttpServletResponse.setContentType(MediaType.APPLICATION_JSON_VALUE);
        pHttpServletResponse.setCharacterEncoding(StandardCharsets.UTF_8.name());
        objectMapper.writeValue(pHttpServletResponse.getWriter(), response);
    }
}