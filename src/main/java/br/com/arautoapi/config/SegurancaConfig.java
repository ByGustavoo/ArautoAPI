package br.com.arautoapi.config;

import br.com.arautoapi.exceptions.handler.GlobalExceptionHandler;
import br.com.arautoapi.service.sessao.SessaoService;
import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfFilter;

import java.util.List;

@Configuration
public class SegurancaConfig {

    @Value("${arautoapi.rede-permitida}")
    private List<String> redePermitida;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, SessaoService sessaoService, GlobalExceptionHandler globalExceptionHandler) throws Exception {
        return http
                .csrf(csrf -> csrf.spa().csrfTokenRepository(tokenLidoPeloFront()))
                .sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(erros -> erros
                        .authenticationEntryPoint(globalExceptionHandler)
                        .accessDeniedHandler(globalExceptionHandler))
                .addFilterBefore(new RedeFilter(redePermitida, globalExceptionHandler), CsrfFilter.class)
                .addFilterBefore(new SessaoFilter(sessaoService), AnonymousAuthenticationFilter.class)
                .authorizeHttpRequests(this::definirPermissoes)
                .build();
    }

    private void definirPermissoes(AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry rotas) {
        rotas
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers("/v1/sessao").permitAll()
                .requestMatchers(HttpMethod.POST, "/v1/preparacao").permitAll()
                .requestMatchers(HttpMethod.GET, "/v1/condominio").permitAll()
                .requestMatchers(HttpMethod.GET, "/v1/sessao/usuarios").permitAll()
                .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                .requestMatchers("/v1/acoes/**", "/v1/usuarios/**", "/v1/dashboard/**", "/v1/relatorios/**").hasRole("SINDICO")
                .requestMatchers(HttpMethod.PUT, "/v1/condominio").hasRole("SINDICO")
                .requestMatchers(HttpMethod.PUT, "/v1/unidades/**").hasRole("SINDICO")
                .requestMatchers(HttpMethod.POST, "/v1/unidades/**").hasRole("SINDICO")
                .requestMatchers(HttpMethod.POST, "/v1/bloqueios/**").hasRole("SINDICO")
                .requestMatchers(HttpMethod.DELETE, "/v1/unidades/**").hasRole("SINDICO")
                .anyRequest().authenticated();
    }

    private CookieCsrfTokenRepository tokenLidoPeloFront() {
        var repositorio = CookieCsrfTokenRepository.withHttpOnlyFalse();
        repositorio.setCookiePath("/");
        repositorio.setCookieCustomizer(cookie -> cookie.sameSite("Strict"));
        return repositorio;
    }
}