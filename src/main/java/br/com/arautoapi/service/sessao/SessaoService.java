package br.com.arautoapi.service.sessao;

import br.com.arautoapi.enums.PerfilUsuario;
import br.com.arautoapi.model.dto.sessao.ExpiracaoSessaoDTO;
import br.com.arautoapi.model.dto.sessao.SessaoAbertaDTO;
import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import br.com.arautoapi.model.entity.sessao.Sessao;
import br.com.arautoapi.model.entity.usuario.Usuario;
import br.com.arautoapi.model.mapper.usuario.UsuarioMapper;
import br.com.arautoapi.repository.sessao.SessaoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class SessaoService {

    private static final SecureRandom SORTEIO = new SecureRandom();
    private static final Duration DURACAO_DO_PORTEIRO = Duration.ofHours(12);
    private static final Duration ESPERA_DO_SINDICO = Duration.ofMinutes(30);

    private final UsuarioMapper usuarioMapper;
    private final SessaoRepository sessaoRepository;

    @Transactional
    public SessaoAbertaDTO salvar(Usuario usuario) {
        var token = sortearToken();
        var agora = OffsetDateTime.now();
        var sessao = new Sessao();

        sessao.setUsuario(usuario);
        sessao.setUltimoUso(agora);
        sessao.setDataCriacao(agora);
        sessao.setToken(resumir(token));
        usuario.setUltimoAcesso(agora);

        sessaoRepository.save(sessao);
        log.info("Sessão aberta! - Usuário: {}", usuario.getUsuario());

        return new SessaoAbertaDTO(token, usuarioMapper.toDTO(usuario));
    }

    @Transactional
    public Optional<UsuarioDTO> buscar(String token, boolean contaComoUso) {
        var sessao = sessaoRepository.findByToken(resumir(token)).filter(this::vale);

        if (contaComoUso) {
            sessao.ifPresent(aberta -> sessaoRepository.renovar(aberta.getId(), OffsetDateTime.now()));
        }

        return sessao.map(Sessao::getUsuario).map(usuarioMapper::toDTO);
    }

    @Transactional
    public void deletar(String token) {
        sessaoRepository.deletarPorToken(resumir(token));
    }

    @Transactional
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.HOURS)
    public void deletarExpiradas() {
        var agora = OffsetDateTime.now();
        var expiracaoSessaoDTO = new ExpiracaoSessaoDTO(
                PerfilUsuario.PORTEIRO,
                agora.minus(DURACAO_DO_PORTEIRO),
                agora.minus(ESPERA_DO_SINDICO));

        sessaoRepository.deletarExpiradas(expiracaoSessaoDTO);
    }

    private boolean vale(Sessao sessao) {
        var usuario = sessao.getUsuario();
        var fim = usuario.getPerfil() == PerfilUsuario.PORTEIRO
                ? sessao.getDataCriacao().plus(DURACAO_DO_PORTEIRO)
                : sessao.getUltimoUso().plus(ESPERA_DO_SINDICO);

        return usuario.isAtivo() && fim.isAfter(OffsetDateTime.now());
    }

    private String sortearToken() {
        var bytes = new byte[32];
        SORTEIO.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String resumir(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("O Java instalado não tem o algoritmo SHA-256!", ex);
        }
    }
}