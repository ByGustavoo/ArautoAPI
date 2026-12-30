package br.com.arautoapi.config;

import br.com.arautoapi.model.dto.usuario.UsuarioResponseDTO;
import br.com.arautoapi.service.sessao.SessaoService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.WebUtils;

import java.io.IOException;
import java.util.Optional;

@RequiredArgsConstructor
public class SessaoFilter extends OncePerRequestFilter {

    public static final String COOKIE = "ARAUTO_SESSAO";

    private final SessaoService sessaoService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        var contaComoUso = !Boolean.parseBoolean(request.getHeader("X-Atualizacao-Automatica"));

        Optional.ofNullable(WebUtils.getCookie(request, COOKIE))
                .map(Cookie::getValue)
                .flatMap(token -> sessaoService.buscar(token, contaComoUso))
                .ifPresent(this::autenticar);

        filterChain.doFilter(request, response);
    }

    private void autenticar(UsuarioResponseDTO usuario) {
        var contexto = SecurityContextHolder.createEmptyContext();
        var permissoes = AuthorityUtils.createAuthorityList("ROLE_" + usuario.perfil());

        contexto.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(usuario, null, permissoes));
        SecurityContextHolder.setContext(contexto);
    }
}