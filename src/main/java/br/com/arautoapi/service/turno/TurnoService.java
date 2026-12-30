package br.com.arautoapi.service.turno;

import br.com.arautoapi.enums.PerfilUsuario;
import br.com.arautoapi.enums.TipoAcao;
import br.com.arautoapi.model.dto.acao.AcaoDTO;
import br.com.arautoapi.model.dto.turno.TurnoResponse;
import br.com.arautoapi.model.entity.turno.Turno;
import br.com.arautoapi.model.entity.usuario.Usuario;
import br.com.arautoapi.model.mapper.turno.TurnoMapper;
import br.com.arautoapi.repository.turno.TurnoRepository;
import br.com.arautoapi.service.acao.AcaoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TurnoService {

    private final TurnoMapper turnoMapper;
    private final AcaoService acaoService;
    private final TurnoRepository turnoRepository;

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

        var turno = new Turno();
        turno.setInicio(agora);
        turno.setPorteiro(porteiro);
        turnoRepository.save(turno);
    }

    private AcaoDTO montarAcao(Turno anterior) {
        return anterior == null
                ? AcaoDTO.semAlvo(TipoAcao.TURNO, "Assumiu a portaria")
                : AcaoDTO.sobrePessoa(TipoAcao.TURNO, "Assumiu a portaria no lugar de", anterior.getPorteiro().getNome());
    }
}