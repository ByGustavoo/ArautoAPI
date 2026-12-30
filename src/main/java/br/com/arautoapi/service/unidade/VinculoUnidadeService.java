package br.com.arautoapi.service.unidade;

import br.com.arautoapi.model.entity.unidade.Unidade;
import br.com.arautoapi.repository.autorizacao.AutorizacaoRepository;
import br.com.arautoapi.repository.encomenda.EncomendaRepository;
import br.com.arautoapi.repository.entrada.EntradaRepository;
import br.com.arautoapi.repository.unidade.MoradorRepository;
import br.com.arautoapi.repository.unidade.VeiculoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class VinculoUnidadeService {

    private final MoradorRepository moradorRepository;
    private final VeiculoRepository veiculoRepository;
    private final EntradaRepository entradaRepository;
    private final EncomendaRepository encomendaRepository;
    private final AutorizacaoRepository autorizacaoRepository;

    @Transactional(readOnly = true)
    public boolean podeExcluir(Unidade unidade) {
        return !moradorRepository.existsByUnidade(unidade)
                && !veiculoRepository.existsByUnidade(unidade)
                && !entradaRepository.existsByUnidade(unidade)
                && !encomendaRepository.existsByUnidade(unidade)
                && !autorizacaoRepository.existsByUnidade(unidade);
    }
}