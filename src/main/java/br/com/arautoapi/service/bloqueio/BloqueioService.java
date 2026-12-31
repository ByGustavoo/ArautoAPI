package br.com.arautoapi.service.bloqueio;

import br.com.arautoapi.exceptions.BloqueioNaoEncontradoException;
import br.com.arautoapi.exceptions.BloqueioRepetidoException;
import br.com.arautoapi.exceptions.PlacaBloqueadaException;
import br.com.arautoapi.model.dto.acao.AcaoDTO;
import br.com.arautoapi.model.dto.bloqueio.BloqueioDetalhadoResponse;
import br.com.arautoapi.model.dto.bloqueio.BloqueioRequest;
import br.com.arautoapi.model.dto.bloqueio.BloqueioResponse;
import br.com.arautoapi.model.dto.bloqueio.DesbloqueioRequest;
import br.com.arautoapi.model.dto.entrada.UltimaEntradaDTO;
import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import br.com.arautoapi.model.entity.autoria.Autoria;
import br.com.arautoapi.model.mapper.bloqueio.BloqueioMapper;
import br.com.arautoapi.repository.bloqueio.BloqueioRepository;
import br.com.arautoapi.repository.entrada.EntradaRepository;
import br.com.arautoapi.service.acao.AcaoService;
import br.com.arautoapi.service.autorizacao.CancelamentoAutorizacaoService;
import br.com.arautoapi.service.usuario.PermissaoService;
import br.com.arautoapi.util.TextoUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BloqueioService {

    private final AcaoService acaoService;
    private final BloqueioMapper bloqueioMapper;
    private final PermissaoService permissaoService;
    private final EntradaRepository entradaRepository;
    private final BloqueioRepository bloqueioRepository;
    private final CancelamentoAutorizacaoService cancelamentoAutorizacaoService;

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public List<BloqueioDetalhadoResponse> listar() {
        log.info("Listando os bloqueios...");
        var tentativas = entradaRepository.buscarUltimasNegadasPorBloqueio()
                .stream()
                .collect(Collectors.toMap(UltimaEntradaDTO::id, UltimaEntradaDTO::dataHora));

        return bloqueioRepository.findByDesbloqueioEmIsNullOrderByDataCriacaoDesc()
                .stream()
                .map(bloqueio -> bloqueioMapper.toDetalhadoResponse(bloqueio, tentativas.get(bloqueio.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<BloqueioResponse> buscarDaPlaca(String placa) {
        return Optional.ofNullable(TextoUtil.normalizarPlaca(placa))
                .flatMap(bloqueioRepository::findFirstByPlacaBuscaAndDesbloqueioEmIsNullOrderByDataCriacaoDesc)
                .map(bloqueioMapper::toResponse);
    }

    @Transactional
    public BloqueioResponse salvar(BloqueioRequest bloqueioRequest, UsuarioDTO usuarioLogado) {
        log.info("Salvando o bloqueio... - Usuário: [{}]", usuarioLogado.id());
        travar();
        var autor = permissaoService.buscarSindico(usuarioLogado);
        validarNovo(bloqueioRequest);

        var bloqueio = bloqueioRepository.saveAndFlush(bloqueioMapper.toEntity(bloqueioRequest, autor));
        acaoService.salvar(AcaoDTO.sobreBloqueio("Bloqueou", bloqueio), autor);
        cancelamentoAutorizacaoService.cancelarAtingidas(bloqueio, autor);
        log.info("Bloqueio salvo! - ID: [{}]", bloqueio.getId());

        return bloqueioMapper.toResponse(bloqueio);
    }

    @Transactional
    public void desbloquear(UUID id, DesbloqueioRequest desbloqueioRequest, UsuarioDTO usuarioLogado) {
        log.info("Desbloqueando... - ID: [{}] - Usuário: [{}]", id, usuarioLogado.id());
        travar();
        var autor = permissaoService.buscarSindico(usuarioLogado);
        var bloqueio = bloqueioRepository.findByIdAndDesbloqueioEmIsNull(id)
                .orElseThrow(() -> {
                    log.error("O bloqueio não existe mais! - ID: [{}]", id);
                    return new BloqueioNaoEncontradoException("O bloqueio não existe mais!");
                });

        bloqueioMapper.desbloquear(desbloqueioRequest, new Autoria(autor, OffsetDateTime.now()), bloqueio);
        acaoService.salvar(AcaoDTO.sobreBloqueio("Desbloqueou", bloqueio), autor);
    }

    @Transactional
    public void travar() {
        bloqueioRepository.travar();
    }

    @Transactional(readOnly = true)
    public void validarPlacaLivre(String placa) {
        if (placaBloqueada(placa)) {
            log.error("A placa está bloqueada!");
            throw new PlacaBloqueadaException("A placa está bloqueada!");
        }
    }

    private void validarNovo(BloqueioRequest bloqueioRequest) {
        var semPlacaNova = bloqueioRequest.placa() == null || placaBloqueada(bloqueioRequest.placa());

        if (bloqueioRequest.nome() == null && semPlacaNova) {
            log.error("A placa já está bloqueada!");
            throw new BloqueioRepetidoException("A placa já está bloqueada!");
        }
        if (nomeBloqueado(bloqueioRequest.nome()) && semPlacaNova) {
            log.error("A pessoa já está bloqueada!");
            throw new BloqueioRepetidoException("A pessoa já está bloqueada!");
        }
    }

    private boolean nomeBloqueado(String nome) {
        return nome != null && bloqueioRepository.existsByNomeBuscaAndDesbloqueioEmIsNull(TextoUtil.normalizar(nome));
    }

    private boolean placaBloqueada(String placa) {
        return placa != null && bloqueioRepository.existsByPlacaBuscaAndDesbloqueioEmIsNull(TextoUtil.normalizarPlaca(placa));
    }
}