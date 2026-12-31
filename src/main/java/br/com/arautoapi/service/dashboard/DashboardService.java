package br.com.arautoapi.service.dashboard;

import br.com.arautoapi.enums.SituacaoDaEntrada;
import br.com.arautoapi.model.dto.dashboard.DashboardResponse;
import br.com.arautoapi.model.dto.dashboard.PeriodoAnteriorResponse;
import br.com.arautoapi.model.dto.dashboard.UltimaNegadaResponse;
import br.com.arautoapi.model.dto.entrada.MovimentoDTO;
import br.com.arautoapi.model.dto.relatorio.PeriodoDTO;
import br.com.arautoapi.repository.entrada.EntradaRepository;
import br.com.arautoapi.service.encomenda.EncomendaService;
import br.com.arautoapi.service.relatorio.RelatorioService;
import br.com.arautoapi.util.DataUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardService {

    private final EncomendaService encomendaService;
    private final RelatorioService relatorioService;
    private final EntradaRepository entradaRepository;

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public DashboardResponse buscar(PeriodoDTO periodo) {
        log.info("Buscando o dashboard... - Início: {} - Fim: {}", periodo.inicio(), periodo.fim());
        var relatorio = relatorioService.buscar(periodo);
        var negadas = listar(periodo, SituacaoDaEntrada.NEGADA);
        var hoje = DataUtil.hoje();

        return new DashboardResponse(
                relatorio.entradasPorDia(),
                relatorio.visitasPorUnidade(),
                relatorio.encomendasPorUnidade(),
                listar(new PeriodoDTO(hoje, hoje), SituacaoDaEntrada.REGISTRADA).size(),
                calcularNormalAteEstaHora(),
                negadas.size(),
                negadas.stream().findFirst().map(this::montarUltimaNegada).orElse(null),
                contarAnterior(periodo.anterior()),
                encomendaService.listarPendentes());
    }

    private List<MovimentoDTO> listar(PeriodoDTO periodo, SituacaoDaEntrada situacao) {
        return entradaRepository.buscarMovimento(DataUtil.inicioDoDia(periodo.inicio()), DataUtil.inicioDoDia(periodo.fim().plusDays(1)))
                .stream()
                .filter(entrada -> entrada.situacao() == situacao)
                .toList();
    }

    private int calcularNormalAteEstaHora() {
        var agora = OffsetDateTime.now();
        var diasDeUso = entradaRepository.buscarDataDaPrimeira()
                .map(primeira -> Math.min(30, DataUtil.diasEntre(primeira, agora)))
                .orElse(0);
        if (diasDeUso == 0) return 0;

        var hoje = DataUtil.hoje();
        var ateEstaHora = listar(new PeriodoDTO(hoje.minusDays(diasDeUso), hoje.minusDays(1)), SituacaoDaEntrada.REGISTRADA)
                .stream()
                .filter(entrada -> !buscarMinuto(entrada.em()).isAfter(buscarMinuto(agora)))
                .count();

        return (int) Math.round((double) ateEstaHora / diasDeUso);
    }

    private LocalTime buscarMinuto(OffsetDateTime dataHora) {
        return DataUtil.noHorarioDoCondominio(dataHora).toLocalTime().truncatedTo(ChronoUnit.MINUTES);
    }

    private UltimaNegadaResponse montarUltimaNegada(MovimentoDTO negada) {
        return new UltimaNegadaResponse(negada.nome(), DataUtil.noHorarioDoCondominio(negada.em()));
    }

    private PeriodoAnteriorResponse contarAnterior(PeriodoDTO anterior) {
        if (anterior.inicio().isBefore(DataUtil.hoje().minusDays(89))) return null;

        return new PeriodoAnteriorResponse(
                listar(anterior, SituacaoDaEntrada.REGISTRADA).size(),
                listar(anterior, SituacaoDaEntrada.NEGADA).size());
    }
}