package br.com.arautoapi.model.dto.consulta;

import br.com.arautoapi.model.dto.autorizacao.AutorizacaoResponse;
import br.com.arautoapi.model.dto.bloqueio.BloqueioResponse;
import br.com.arautoapi.model.dto.encomenda.EncomendaPendenteResponse;
import br.com.arautoapi.model.dto.unidade.EnderecoUnidadeResponse;
import br.com.arautoapi.model.dto.unidade.UnidadeResponse;

import java.util.List;
import java.util.Map;

public record ContextoConsultaDTO(

        List<BloqueioResponse> bloqueios,

        Map<EnderecoUnidadeResponse, UnidadeResponse> unidades,

        Map<String, List<VisitaResponse>> visitasPorPessoa,

        Map<String, AutorizacaoResponse> autorizacoesDeHoje,

        Map<EnderecoUnidadeResponse, List<VisitaResponse>> visitasPorUnidade,

        Map<EnderecoUnidadeResponse, List<EncomendaPendenteResponse>> encomendasPorUnidade

) {}