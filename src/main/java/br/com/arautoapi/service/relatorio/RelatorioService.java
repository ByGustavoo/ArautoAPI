package br.com.arautoapi.service.relatorio;

import br.com.arautoapi.enums.SituacaoDaEntrada;
import br.com.arautoapi.enums.TipoPessoa;
import br.com.arautoapi.model.dto.entrada.MovimentoDTO;
import br.com.arautoapi.model.dto.relatorio.EntradasPorDiaResponse;
import br.com.arautoapi.model.dto.relatorio.PeriodoDTO;
import br.com.arautoapi.model.dto.relatorio.RelatorioResponse;
import br.com.arautoapi.model.dto.relatorio.TotalDaUnidadeResponse;
import br.com.arautoapi.model.dto.unidade.MoradorResponse;
import br.com.arautoapi.model.dto.unidade.TotalDaUnidadeDTO;
import br.com.arautoapi.model.dto.unidade.UnidadeResponse;
import br.com.arautoapi.model.entity.unidade.Unidade;
import br.com.arautoapi.repository.encomenda.EncomendaRepository;
import br.com.arautoapi.repository.entrada.EntradaRepository;
import br.com.arautoapi.service.unidade.UnidadeService;
import br.com.arautoapi.util.DataUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RelatorioService {

    private final UnidadeService unidadeService;
    private final EntradaRepository entradaRepository;
    private final EncomendaRepository encomendaRepository;

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public RelatorioResponse buscar(PeriodoDTO periodo) {
        log.info("Montando o relatório... - Início: {} - Fim: {}", periodo.inicio(), periodo.fim());
        var inicio = DataUtil.inicioDoDia(periodo.inicio());
        var fim = DataUtil.inicioDoDia(periodo.fim().plusDays(1));

        var unidades = unidadeService.detalharTodas();
        var entradas = entradaRepository.buscarMovimento(inicio, fim)
                .stream()
                .filter(entrada -> entrada.situacao() == SituacaoDaEntrada.REGISTRADA)
                .toList();
        var visitas = entradas.stream()
                .filter(entrada -> entrada.idUnidade() != null)
                .collect(Collectors.groupingBy(MovimentoDTO::idUnidade, Collectors.counting()));
        var encomendas = encomendaRepository.contarPorUnidade(inicio, fim)
                .stream()
                .collect(Collectors.toMap(TotalDaUnidadeDTO::idUnidade, TotalDaUnidadeDTO::total));

        return new RelatorioResponse(
                contarPorDia(periodo, entradas),
                ordenarPorTotal(visitas, unidades),
                ordenarPorTotal(encomendas, unidades));
    }

    private List<EntradasPorDiaResponse> contarPorDia(PeriodoDTO periodo, List<MovimentoDTO> entradas) {
        var porDia = entradas.stream().collect(Collectors.groupingBy(
                entrada -> DataUtil.diaNoCondominio(entrada.em()),
                Collectors.groupingBy(MovimentoDTO::tipo, Collectors.counting())));

        return periodo.inicio()
                .datesUntil(periodo.fim().plusDays(1))
                .map(dia -> montarDia(dia, porDia.getOrDefault(dia, Map.of())))
                .toList();
    }

    private EntradasPorDiaResponse montarDia(LocalDate dia, Map<TipoPessoa, Long> totais) {
        return new EntradasPorDiaResponse(
                dia,
                totais.getOrDefault(TipoPessoa.VISITANTE, 0L).intValue(),
                totais.getOrDefault(TipoPessoa.ENTREGADOR, 0L).intValue());
    }

    private List<TotalDaUnidadeResponse> ordenarPorTotal(Map<UUID, Long> totais, Map<Unidade, UnidadeResponse> unidades) {
        return unidades.entrySet()
                .stream()
                .filter(unidade -> totais.containsKey(unidade.getKey().getId()))
                .map(unidade -> montarTotal(unidade.getValue(), totais.get(unidade.getKey().getId())))
                .sorted(Comparator.comparingInt(TotalDaUnidadeResponse::total).reversed())
                .toList();
    }

    private TotalDaUnidadeResponse montarTotal(UnidadeResponse unidade, long total) {
        var titular = unidade.moradores()
                .stream()
                .filter(MoradorResponse::titular)
                .map(MoradorResponse::nome)
                .findFirst()
                .orElse(null);

        return new TotalDaUnidadeResponse(unidade.unidade(), (int) total, titular);
    }
}