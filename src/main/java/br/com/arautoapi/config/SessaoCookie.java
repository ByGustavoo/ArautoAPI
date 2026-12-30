package br.com.arautoapi.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

@Component
public class SessaoCookie {

    public static final String NOME = "ARAUTO_SESSAO";

    @Value("${arautoapi.sessao.cookie-seguro}")
    private boolean cookieSeguro;

    @Value("${server.servlet.context-path}")
    private String caminhoDaAplicacao;

    public String montar(String token) {
        return definir(token).build().toString();
    }

    public String apagar() {
        return definir("").maxAge(0).build().toString();
    }

    private ResponseCookie.ResponseCookieBuilder definir(String valor) {
        return ResponseCookie.from(NOME, valor)
                .httpOnly(true)
                .sameSite("Strict")
                .secure(cookieSeguro)
                .path(caminhoDaAplicacao);
    }
}