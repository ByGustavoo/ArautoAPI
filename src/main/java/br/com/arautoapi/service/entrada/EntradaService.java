package br.com.arautoapi.service.entrada;

import br.com.arautoapi.model.dto.entrada.RegistroDeEntradaResponse;
import br.com.arautoapi.model.entity.unidade.Unidade;
import br.com.arautoapi.model.mapper.entrada.EntradaMapper;
import br.com.arautoapi.repository.entrada.EntradaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EntradaService {

    private final EntradaMapper entradaMapper;
    private final EntradaRepository entradaRepository;

    @Transactional(readOnly = true)
    public List<RegistroDeEntradaResponse> listarDaUnidade(Unidade unidade) {
        return entradaRepository.findByUnidadeOrderByDataCriacaoDesc(unidade)
                .stream()
                .map(entradaMapper::toRegistroResponse)
                .toList();
    }
}