package br.com.arautoapi.service.turno;

import br.com.arautoapi.enums.PerfilUsuario;
import br.com.arautoapi.enums.TipoAcao;
import br.com.arautoapi.exceptions.PermissaoNegadaException;
import br.com.arautoapi.exceptions.PorteiroInvalidoException;
import br.com.arautoapi.model.dto.acao.AcaoDTO;
import br.com.arautoapi.model.dto.turno.TurnoResponse;
import br.com.arautoapi.model.entity.turno.Turno;
import br.com.arautoapi.model.entity.usuario.Usuario;
import br.com.arautoapi.model.mapper.turno.TurnoMapper;
import br.com.arautoapi.repository.turno.TurnoRepository;
import br.com.arautoapi.repository.usuario.UsuarioRepository;
import br.com.arautoapi.service.acao.AcaoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TurnoService {

    private final TurnoMapper turnoMapper;
    private final AcaoService acaoService;
    private final TurnoRepository turnoRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public Optional<TurnoResponse> buscarAtual() {
        return turnoRepository.findByFimIsNull().map(turnoMapper::toResponse);
    }

    @Transactional
    public void assumir(Usuario usuario) {
        if (usuario.getPerfil() != PerfilUsuario.PORTEIRO) return;

        turnoRepository.travar();
        var anterior = turnoRepository.findByFimIsNull().orElse(null);

        if (anterior != null && anterior.getPorteiro().getId().equals(usuario.getId())) return;

        trocar(anterior, usuario);
        acaoService.salvar(montarAcao(anterior), usuario);
        log.info("Turno assumido! - Porteiro: [{}]", usuario.getId());
    }

    @Transactional
    public Usuario passar(UUID idPorteiro, Usuario autor) {
        turnoRepository.travar();
        var atual = turnoRepository.findByFimIsNull()
                .filter(turno -> turno.getPorteiro().getId().equals(autor.getId()))
                .orElseThrow(() -> {
                    log.error("Só quem está na portaria pode passar o turno!");
                    return new PermissaoNegadaException("Só quem está na portaria pode passar o turno!");
                });
        var proximo = usuarioRepository.findByIdAndAtivoTrue(idPorteiro)
                .filter(usuario -> usuario.getPerfil() == PerfilUsuario.PORTEIRO)
                .filter(usuario -> !usuario.getId().equals(autor.getId()))
                .orElseThrow(() -> {
                    log.error("Escolha um porteiro que possa entrar! - ID: [{}]", idPorteiro);
                    return new PorteiroInvalidoException("Escolha um porteiro que possa entrar!");
                });

        trocar(atual, proximo);
        acaoService.salvar(AcaoDTO.sobrePessoa(TipoAcao.TURNO, "Passou o turno para", proximo.getNome()), autor);

        return proximo;
    }

    @Transactional
    public void liberar(Usuario usuario) {
        turnoRepository.travar();

        turnoRepository.findByFimIsNull()
                .filter(turno -> turno.getPorteiro().getId().equals(usuario.getId()))
                .ifPresent(turno -> turno.setFim(OffsetDateTime.now()));
    }

    private void trocar(Turno anterior, Usuario porteiro) {
        var agora = OffsetDateTime.now();

        if (anterior != null) {
            anterior.setFim(agora);
            turnoRepository.saveAndFlush(anterior);
        }

        turnoRepository.save(turnoMapper.toEntity(porteiro, agora));
    }

    private AcaoDTO montarAcao(Turno anterior) {
        return anterior == null
                ? AcaoDTO.semAlvo(TipoAcao.TURNO, "Assumiu a portaria")
                : AcaoDTO.sobrePessoa(TipoAcao.TURNO, "Assumiu a portaria no lugar de", anterior.getPorteiro().getNome());
    }
}