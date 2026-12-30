package br.com.arautoapi.service.consulta;

import br.com.arautoapi.model.dto.consulta.ConsultadoDTO;
import br.com.arautoapi.model.dto.consulta.ContextoConsultaDTO;
import br.com.arautoapi.model.dto.consulta.MoradorConsultadoDTO;
import br.com.arautoapi.model.dto.consulta.VisitaResponse;
import br.com.arautoapi.model.dto.consulta.VisitanteDTO;
import br.com.arautoapi.model.dto.encomenda.EncomendaPendenteResponse;
import br.com.arautoapi.model.dto.unidade.UnidadeResponse;
import br.com.arautoapi.model.mapper.bloqueio.BloqueioMapper;
import br.com.arautoapi.model.mapper.entrada.EntradaMapper;
import br.com.arautoapi.repository.entrada.EntradaRepository;
import br.com.arautoapi.service.autorizacao.AutorizacaoService;
import br.com.arautoapi.service.bloqueio.BloqueioService;
import br.com.arautoapi.service.encomenda.EncomendaService;
import br.com.arautoapi.util.TextoUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ContextoConsultaService {

    private final EntradaMapper entradaMapper;
    private final BloqueioMapper bloqueioMapper;
    private final BloqueioService bloqueioService;
    private final EncomendaService encomendaService;
    private final EntradaRepository entradaRepository;
    private final AutorizacaoService autorizacaoService;

    @Transactional(readOnly = true)
    public ContextoConsultaDTO montar(List<ConsultadoDTO> encontrados, Collection<UnidadeResponse> unidades) {
        var visitas = entradaRepository.buscarVisitas(listarNomes(encontrados), listarChaves(encontrados));

        return new ContextoConsultaDTO(
                bloqueioService.listar().stream().map(bloqueioMapper::toResponse).toList(),
                unidades.stream().collect(Collectors.toMap(UnidadeResponse::unidade, Function.identity())),
                visitas.stream().collect(Collectors.groupingBy(
                        entrada -> VisitanteDTO.montarChave(entrada.getNome(), entrada.getPlaca()),
                        Collectors.mapping(entradaMapper::toVisitaResponse, Collectors.toList()))),
                autorizacaoService.listarDeHoje().stream().collect(Collectors.toMap(
                        autorizacao -> TextoUtil.normalizar(autorizacao.nome()),
                        Function.identity(),
                        (maisNova, maisAntiga) -> maisNova)),
                visitas.stream()
                        .filter(entrada -> entrada.getUnidade() != null)
                        .map(entradaMapper::toVisitaResponse)
                        .collect(Collectors.groupingBy(VisitaResponse::unidade)),
                encomendaService.listarPendentes().stream().collect(Collectors.groupingBy(EncomendaPendenteResponse::unidade)));
    }

    private Set<String> listarNomes(List<ConsultadoDTO> encontrados) {
        return encontrados.stream()
                .filter(VisitanteDTO.class::isInstance)
                .map(visitante -> TextoUtil.normalizar(visitante.nome()))
                .collect(Collectors.toSet());
    }

    private Set<String> listarChaves(List<ConsultadoDTO> encontrados) {
        return encontrados.stream()
                .filter(MoradorConsultadoDTO.class::isInstance)
                .map(MoradorConsultadoDTO.class::cast)
                .map(MoradorConsultadoDTO::chaveDaUnidade)
                .collect(Collectors.toSet());
    }
}