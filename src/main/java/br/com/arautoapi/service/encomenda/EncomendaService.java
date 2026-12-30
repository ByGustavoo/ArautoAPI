package br.com.arautoapi.service.encomenda;

import br.com.arautoapi.model.dto.encomenda.EncomendaPendenteResponse;
import br.com.arautoapi.model.dto.encomenda.RetiradaResponse;
import br.com.arautoapi.model.entity.encomenda.Encomenda;
import br.com.arautoapi.model.entity.unidade.Unidade;
import br.com.arautoapi.model.mapper.encomenda.EncomendaMapper;
import br.com.arautoapi.repository.encomenda.EncomendaRepository;
import br.com.arautoapi.util.DataUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EncomendaService {

    private final EncomendaMapper encomendaMapper;
    private final EncomendaRepository encomendaRepository;

    @Transactional(readOnly = true)
    public List<EncomendaPendenteResponse> listarPendentes() {
        return encomendaRepository.findByRetiradaEmIsNullOrderByDataCriacao()
                .stream()
                .map(this::montarPendente)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EncomendaPendenteResponse> listarPendentes(Unidade unidade) {
        return encomendaRepository.findByUnidadeAndRetiradaEmIsNullOrderByDataCriacao(unidade)
                .stream()
                .map(this::montarPendente)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RetiradaResponse> listarRetiradas(Unidade unidade) {
        return encomendaRepository.findByUnidadeAndRetiradaEmIsNotNullOrderByRetiradaEmDesc(unidade)
                .stream()
                .map(this::montarRetirada)
                .toList();
    }

    private EncomendaPendenteResponse montarPendente(Encomenda encomenda) {
        return encomendaMapper.toPendenteResponse(encomenda, DataUtil.diasEntre(encomenda.getDataCriacao(), OffsetDateTime.now()));
    }

    private RetiradaResponse montarRetirada(Encomenda encomenda) {
        return encomendaMapper.toRetiradaResponse(encomenda, DataUtil.diasEntre(encomenda.getDataCriacao(), encomenda.getRetiradaEm()));
    }
}