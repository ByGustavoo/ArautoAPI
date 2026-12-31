package br.com.arautoapi.service.sessao;

import br.com.arautoapi.enums.PerfilUsuario;
import br.com.arautoapi.exceptions.UsuarioSemAcessoException;
import br.com.arautoapi.model.dto.sessao.ExpiracaoSessaoDTO;
import br.com.arautoapi.model.dto.sessao.SessaoAbertaDTO;
import br.com.arautoapi.model.dto.sessao.SessaoRequest;
import br.com.arautoapi.model.dto.turno.TurnoRequest;
import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import br.com.arautoapi.model.entity.sessao.Sessao;
import br.com.arautoapi.model.entity.usuario.Usuario;
import br.com.arautoapi.model.mapper.sessao.SessaoMapper;
import br.com.arautoapi.model.mapper.usuario.UsuarioMapper;
import br.com.arautoapi.repository.sessao.SessaoRepository;
import br.com.arautoapi.repository.usuario.UsuarioRepository;
import br.com.arautoapi.service.turno.TurnoService;
import br.com.arautoapi.service.usuario.PermissaoService;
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
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class SessaoService {

    private static final SecureRandom SORTEIO = new SecureRandom();
    private static final Duration DURACAO_DO_PORTEIRO = Duration.ofHours(12);
    private static final Duration ESPERA_DO_SINDICO = Duration.ofMinutes(30);

    private final SessaoMapper sessaoMapper;
    private final TurnoService turnoService;
    private final UsuarioMapper usuarioMapper;
    private final PermissaoService permissaoService;
    private final SessaoRepository sessaoRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional
    public SessaoAbertaDTO salvar(SessaoRequest sessaoRequest) {
        usuarioRepository.travar();
        var usuario = buscarQuemPodeEntrar(sessaoRequest.idUsuario());
        turnoService.assumir(usuario);

        return abrir(usuario);
    }

    @Transactional
    public SessaoAbertaDTO passarTurno(TurnoRequest turnoRequest, SessaoAbertaDTO sessaoAtual) {
        log.info("Passando o turno... - De: [{}] - Para: [{}]", sessaoAtual.usuario().id(), turnoRequest.idPorteiro());
        usuarioRepository.travar();
        var autor = permissaoService.buscarUsuario(sessaoAtual.usuario());
        var proximo = turnoService.passar(turnoRequest.idPorteiro(), autor);
        deletar(sessaoAtual.token());

        return abrir(proximo);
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
        log.info("Encerrando a sessão...");
        sessaoRepository.deletarPorToken(resumir(token));
    }

    @Transactional
    @Scheduled(fixedRate = 1, timeUnit = TimeUnit.HOURS)
    public void deletarExpiradas() {
        log.info("Deletando as sessões expiradas...");
        var agora = OffsetDateTime.now();
        var expiracaoSessaoDTO = new ExpiracaoSessaoDTO(
                PerfilUsuario.PORTEIRO,
                agora.minus(DURACAO_DO_PORTEIRO),
                agora.minus(ESPERA_DO_SINDICO));

        sessaoRepository.deletarExpiradas(expiracaoSessaoDTO);
    }

    private Usuario buscarQuemPodeEntrar(UUID idUsuario) {
        return usuarioRepository.findByIdAndAtivoTrue(idUsuario)
                .orElseThrow(() -> {
                    log.error("Esta pessoa não pode mais entrar! - ID: [{}]", idUsuario);
                    return new UsuarioSemAcessoException("Esta pessoa não pode mais entrar!");
                });
    }

    private SessaoAbertaDTO abrir(Usuario usuario) {
        var token = sortearToken();
        var agora = OffsetDateTime.now();
        usuario.setUltimoAcesso(agora);
        sessaoRepository.save(sessaoMapper.toEntity(usuario, resumir(token), agora));
        log.info("Sessão aberta! - Usuário: [{}]", usuario.getId());

        return new SessaoAbertaDTO(token, usuarioMapper.toDTO(usuario));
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
            log.error("O Java instalado não tem o algoritmo SHA-256!", ex);
            throw new IllegalStateException("O Java instalado não tem o algoritmo SHA-256!", ex);
        }
    }
}