package br.com.arautoapi.service.turno;

import br.com.arautoapi.enums.PerfilUsuario;
import br.com.arautoapi.enums.SituacaoDaEntrada;
import br.com.arautoapi.model.dto.encomenda.EncomendaPendenteResponse;
import br.com.arautoapi.model.dto.turno.NumerosDoTurnoResponse;
import br.com.arautoapi.model.dto.turno.PassagemDeTurnoResponse;
import br.com.arautoapi.model.dto.usuario.QuemPodeEntrarResponse;
import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import br.com.arautoapi.model.entity.turno.Turno;
import br.com.arautoapi.repository.encomenda.EncomendaRepository;
import br.com.arautoapi.repository.entrada.EntradaRepository;
import br.com.arautoapi.repository.turno.TurnoRepository;
import br.com.arautoapi.service.autorizacao.AutorizacaoService;
import br.com.arautoapi.service.encomenda.EncomendaService;
import br.com.arautoapi.service.recado.RecadoService;
import br.com.arautoapi.service.usuario.UsuarioService;
import br.com.arautoapi.util.DataUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PassagemDeTurnoService {

    private final TurnoService turnoService;
    private final RecadoService recadoService;
    private final UsuarioService usuarioService;
    private final TurnoRepository turnoRepository;
    private final EncomendaService encomendaService;
    private final EntradaRepository entradaRepository;
    private final AutorizacaoService autorizacaoService;
    private final EncomendaRepository encomendaRepository;

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public PassagemDeTurnoResponse buscar(UsuarioDTO usuarioLogado) {
        log.info("Buscando o turno atual... - Usuário: [{}]", usuarioLogado.id());
        var pendentes = encomendaService.listarPendentes();

        return new PassagemDeTurnoResponse(
                turnoService.buscarAtual().orElse(null),
                listarQuemPodeAssumir(usuarioLogado),
                contarDesde(buscarInicio()),
                recadoService.listarEmAberto(usuarioLogado),
                recadoService.listarResolvidos(usuarioLogado),
                autorizacaoService.listarEsperados().size(),
                pendentes.size(),
                (int) pendentes.stream().filter(EncomendaPendenteResponse::estaParada).count());
    }

    private List<QuemPodeEntrarResponse> listarQuemPodeAssumir(UsuarioDTO usuarioLogado) {
        return usuarioService.listarQuemPodeEntrar()
                .stream()
                .filter(usuario -> usuario.perfil() == PerfilUsuario.PORTEIRO)
                .filter(usuario -> !usuario.id().equals(usuarioLogado.id()))
                .toList();
    }

    private OffsetDateTime buscarInicio() {
        return turnoRepository.findByFimIsNull()
                .map(Turno::getInicio)
                .orElseGet(() -> DataUtil.inicioDoDia(DataUtil.hoje()));
    }

    private NumerosDoTurnoResponse contarDesde(OffsetDateTime inicio) {
        return new NumerosDoTurnoResponse(
                entradaRepository.countBySituacaoAndDataCriacaoGreaterThanEqual(SituacaoDaEntrada.REGISTRADA, inicio),
                entradaRepository.countBySituacaoAndDataCriacaoGreaterThanEqual(SituacaoDaEntrada.NEGADA, inicio),
                encomendaRepository.countByDataCriacaoGreaterThanEqual(inicio),
                encomendaRepository.countByRetiradaEmGreaterThanEqual(inicio));
    }
}