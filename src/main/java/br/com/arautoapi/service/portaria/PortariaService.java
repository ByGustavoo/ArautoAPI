package br.com.arautoapi.service.portaria;

import br.com.arautoapi.model.dto.encomenda.EncomendaPendenteResponse;
import br.com.arautoapi.model.dto.portaria.PainelPortariaResponse;
import br.com.arautoapi.model.dto.portaria.ResumoPortariaResponse;
import br.com.arautoapi.model.dto.recado.RecadoResponse;
import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import br.com.arautoapi.service.autorizacao.AutorizacaoService;
import br.com.arautoapi.service.encomenda.EncomendaService;
import br.com.arautoapi.service.entrada.EntradaService;
import br.com.arautoapi.service.recado.RecadoService;
import br.com.arautoapi.service.turno.TurnoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;

@Slf4j
@Service
@RequiredArgsConstructor
public class PortariaService {

    private final TurnoService turnoService;
    private final RecadoService recadoService;
    private final EntradaService entradaService;
    private final EncomendaService encomendaService;
    private final AutorizacaoService autorizacaoService;

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public PainelPortariaResponse buscarPainel(UsuarioDTO usuarioLogado) {
        log.debug("Buscando o painel da portaria... - Usuário: [{}]", usuarioLogado.id());
        var naoLidosPrimeiro = recadoService.listarEmAberto(usuarioLogado)
                .stream()
                .sorted(Comparator.comparing(RecadoResponse::lido))
                .toList();

        return new PainelPortariaResponse(
                autorizacaoService.listarDeHoje(),
                entradaService.listarDeHoje(),
                naoLidosPrimeiro,
                encomendaService.listarPendentes());
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public ResumoPortariaResponse buscarResumo(UsuarioDTO usuarioLogado) {
        log.debug("Buscando o resumo da portaria... - Usuário: [{}]", usuarioLogado.id());
        var pendentes = encomendaService.listarPendentes();
        var recados = recadoService.listarEmAberto(usuarioLogado);

        return new ResumoPortariaResponse(
                pendentes.size(),
                pendentes.stream().filter(EncomendaPendenteResponse::estaParada).toList(),
                recados.size(),
                (int) recados.stream().filter(recado -> !recado.lido()).count(),
                recados.stream().map(RecadoResponse::dataHora).findFirst().orElse(null),
                turnoService.buscarAtual().orElse(null));
    }
}