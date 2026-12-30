package br.com.arautoapi.config;

import br.com.arautoapi.exceptions.handler.GlobalExceptionHandler;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.web.util.matcher.IpAddressMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

public class RedeFilter extends OncePerRequestFilter {

    private final List<IpAddressMatcher> permitidos;
    private final GlobalExceptionHandler globalExceptionHandler;

    public RedeFilter(List<String> enderecos, GlobalExceptionHandler globalExceptionHandler) {
        this.globalExceptionHandler = globalExceptionHandler;
        this.permitidos = enderecos.stream().map(String::trim).map(IpAddressMatcher::new).toList();
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        if (permitidos.stream().noneMatch(permitido -> permitido.matches(request))) {
            globalExceptionHandler.recusarRede(request, response);
            return;
        }

        filterChain.doFilter(request, response);
    }
}