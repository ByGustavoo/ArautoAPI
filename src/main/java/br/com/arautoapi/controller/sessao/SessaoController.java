package br.com.arautoapi.controller.sessao;

import br.com.arautoapi.config.SessaoFilter;
import br.com.arautoapi.model.dto.sessao.LoginRequestDTO;
import br.com.arautoapi.model.dto.sessao.LoginResponseDTO;
import br.com.arautoapi.model.dto.sessao.NovaSenhaRequestDTO;
import br.com.arautoapi.model.dto.sessao.SessaoAberta;
import br.com.arautoapi.model.dto.usuario.UsuarioResponseDTO;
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

    @Value("${arautoapi.sessao.cookie-seguro}")
    private boolean cookieSeguro;

    @Value("${server.servlet.context-path}")
    private String caminhoDaAplicacao;

    @Override
    public ResponseEntity<UsuarioResponseDTO> buscarSessao(UsuarioResponseDTO usuario) {
        return usuario == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(usuario);
    }

    @Override
    public ResponseEntity<LoginResponseDTO> salvarSessao(LoginRequestDTO loginRequestDTO) {
        return responderLogin(loginService.entrar(loginRequestDTO));
    }

    @Override
    public ResponseEntity<LoginResponseDTO> salvarSenha(NovaSenhaRequestDTO novaSenhaRequestDTO) {
        return responderLogin(loginService.trocarSenhaProvisoria(novaSenhaRequestDTO));
    }

    @Override
    public ResponseEntity<Void> deletarSessao(String token) {
        if (token != null) sessaoService.deletar(token);

        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, montarCookie("").maxAge(0).build().toString())
                .build();
    }

    private ResponseEntity<LoginResponseDTO> responderLogin(SessaoAberta sessao) {
        var resposta = ResponseEntity.status(HttpStatus.CREATED);

        if (sessao.token() != null) {
            resposta.header(HttpHeaders.SET_COOKIE, montarCookie(sessao.token()).build().toString());
        }

        return resposta.body(new LoginResponseDTO(sessao.usuario(), sessao.token() == null));
    }

    private ResponseCookie.ResponseCookieBuilder montarCookie(String valor) {
        return ResponseCookie.from(SessaoFilter.COOKIE, valor)
                .httpOnly(true)
                .sameSite("Strict")
                .secure(cookieSeguro)
                .path(caminhoDaAplicacao);
    }
}