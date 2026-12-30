package br.com.arautoapi.controller.sessao;

import br.com.arautoapi.config.SessaoFilter;
import br.com.arautoapi.model.dto.sessao.LoginRequest;
import br.com.arautoapi.model.dto.sessao.LoginResponse;
import br.com.arautoapi.model.dto.sessao.NovaSenhaRequest;
import br.com.arautoapi.model.dto.sessao.SessaoAbertaDTO;
import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import br.com.arautoapi.model.dto.usuario.UsuarioResponse;
import br.com.arautoapi.model.mapper.usuario.UsuarioMapper;
import br.com.arautoapi.service.sessao.LoginService;
import br.com.arautoapi.service.sessao.SessaoService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/sessao")
public class SessaoController implements SessaoDocs {

    private final LoginService loginService;
    private final SessaoService sessaoService;
    private final UsuarioMapper usuarioMapper;

    @Value("${arautoapi.sessao.cookie-seguro}")
    private boolean cookieSeguro;

    @Value("${server.servlet.context-path}")
    private String caminhoDaAplicacao;

    @Override
    public ResponseEntity<UsuarioResponse> buscarSessao(UsuarioDTO usuarioDTO) {
        return usuarioDTO == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(usuarioMapper.toResponse(usuarioDTO));
    }

    @Override
    public ResponseEntity<LoginResponse> salvarSessao(LoginRequest loginRequest) {
        return responderLogin(loginService.entrar(loginRequest));
    }

    @Override
    public ResponseEntity<LoginResponse> salvarSenha(NovaSenhaRequest novaSenhaRequest) {
        return responderLogin(loginService.trocarSenhaProvisoria(novaSenhaRequest));
    }

    @Override
    public ResponseEntity<Void> deletarSessao(String token) {
        if (token != null) sessaoService.deletar(token);

        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, montarCookie("").maxAge(0).build().toString())
                .build();
    }

    private ResponseEntity<LoginResponse> responderLogin(SessaoAbertaDTO sessao) {
        var resposta = ResponseEntity.status(HttpStatus.CREATED);

        if (sessao.token() != null) {
            resposta.header(HttpHeaders.SET_COOKIE, montarCookie(sessao.token()).build().toString());
        }

        return resposta.body(new LoginResponse(usuarioMapper.toResponse(sessao.usuario()), sessao.token() == null));
    }

    private ResponseCookie.ResponseCookieBuilder montarCookie(String valor) {
        return ResponseCookie.from(SessaoFilter.COOKIE, valor)
                .httpOnly(true)
                .sameSite("Strict")
                .secure(cookieSeguro)
                .path(caminhoDaAplicacao);
    }
}