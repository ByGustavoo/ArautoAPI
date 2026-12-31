package br.com.arautoapi.service.consulta;

import br.com.arautoapi.model.dto.consulta.ConsultaResponse;
import br.com.arautoapi.model.dto.consulta.ConsultadoDTO;
import br.com.arautoapi.model.dto.consulta.ContextoConsultaDTO;
import br.com.arautoapi.model.dto.consulta.MoradorConsultadoDTO;
import br.com.arautoapi.model.dto.consulta.PessoaConsultadaResponse;
import br.com.arautoapi.model.dto.unidade.MoradorResponse;
import br.com.arautoapi.model.dto.unidade.UnidadeResponse;
import br.com.arautoapi.model.dto.unidade.VeiculoResponse;
import br.com.arautoapi.model.entity.unidade.Unidade;
import br.com.arautoapi.service.autorizacao.AutorizacaoService;
import br.com.arautoapi.service.pessoa.PessoaService;
import br.com.arautoapi.service.unidade.UnidadeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.text.Collator;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConsultaService {

    private static final Collator ORDEM_ALFABETICA = Collator.getInstance(Locale.of("pt", "BR"));

    private final PessoaService pessoaService;
    private final UnidadeService unidadeService;
    private final ComparacaoService comparacaoService;
    private final AutorizacaoService autorizacaoService;
    private final ContextoConsultaService contextoConsultaService;
    private final PessoaConsultadaService pessoaConsultadaService;

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public ConsultaResponse consultar(String busca) {
        log.info("Consultando pessoas...");
        var unidades = unidadeService.detalharTodas();
        var candidatos = listarCandidatos(busca, unidades);
        var exatas = candidatos.stream().filter(candidato -> ehExata(candidato, busca)).toList();
        var parecidas = candidatos.stream()
                .filter(candidato -> !ehExata(candidato, busca))
                .filter(candidato -> ehParecida(candidato, busca, exatas.isEmpty()))
                .toList();

        var encontrados = Stream.concat(exatas.stream(), parecidas.stream()).toList();
        var contexto = contextoConsultaService.montar(encontrados, unidades.values());

        return new ConsultaResponse(
                !exatas.isEmpty(),
                Stream.concat(descrever(exatas, contexto), descrever(parecidas, contexto)).toList());
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Optional<PessoaConsultadaResponse> buscarPessoa(String nome) {
        log.info("Buscando a pessoa pelo nome...");
        return pessoaService.buscarVisitante(nome)
                .map(visitante -> pessoaConsultadaService.descrever(
                        visitante,
                        contextoConsultaService.montar(List.of(visitante), unidadeService.detalharTodas().values())));
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Optional<PessoaConsultadaResponse> buscarPessoaAutorizada(UUID idAutorizacao) {
        log.info("Buscando a pessoa da autorização... - ID: [{}]", idAutorizacao);
        return autorizacaoService.listar()
                .stream()
                .filter(autorizacao -> autorizacao.id().equals(idAutorizacao))
                .findFirst()
                .flatMap(autorizacao -> buscarPessoa(autorizacao.nome()));
    }

    private List<ConsultadoDTO> listarCandidatos(String busca, Map<Unidade, UnidadeResponse> unidades) {
        var moradores = unidades.entrySet()
                .stream()
                .flatMap(unidade -> unidade.getValue().moradores()
                        .stream()
                        .map(morador -> montarMorador(morador, unidade, busca)));

        return Stream.<ConsultadoDTO>concat(pessoaService.listarVisitantes().stream(), moradores).toList();
    }

    private MoradorConsultadoDTO montarMorador(MoradorResponse morador, Map.Entry<Unidade, UnidadeResponse> unidade, String busca) {
        var veiculos = unidade.getValue().veiculos().stream().map(VeiculoResponse::placa).toList();
        var placas = morador.titular() ? veiculos : List.<String>of();
        var placa = placas.stream()
                .filter(candidata -> comparacaoService.placaCombina(candidata, busca))
                .findFirst()
                .or(() -> placas.stream().findFirst())
                .orElse(null);

        return new MoradorConsultadoDTO(morador.nome(), placa, placas, unidade.getKey().getChave(), unidade.getValue());
    }

    private boolean ehExata(ConsultadoDTO candidato, String busca) {
        return candidato.temNome() && comparacaoService.nomeCombina(candidato.nome(), busca)
                || candidato.placas().stream().anyMatch(placa -> comparacaoService.placaCombina(placa, busca));
    }

    private boolean ehParecida(ConsultadoDTO candidato, String busca, boolean semExata) {
        return candidato.temNome() && (comparacaoService.nomeParecido(candidato.nome(), busca)
                || semExata && comparacaoService.primeiroNomeParecido(candidato.nome(), busca));
    }

    private Stream<PessoaConsultadaResponse> descrever(List<ConsultadoDTO> encontrados, ContextoConsultaDTO contexto) {
        return encontrados.stream()
                .map(encontrado -> pessoaConsultadaService.descrever(encontrado, contexto))
                .sorted(Comparator.comparingInt(this::definirPrioridade).thenComparing(PessoaConsultadaResponse::nome, ORDEM_ALFABETICA));
    }

    private int definirPrioridade(PessoaConsultadaResponse pessoa) {
        return switch (pessoa.status()) {
            case BLOQUEADO -> 0;
            case AUTORIZADO -> 1;
            default -> 2;
        };
    }
}