package br.com.arautoapi.service.unidade;

import br.com.arautoapi.model.dto.unidade.PaginaDaUnidadeResponse;
import br.com.arautoapi.service.encomenda.EncomendaService;
import br.com.arautoapi.service.entrada.EntradaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaginaUnidadeService {

    private final UnidadeService unidadeService;
    private final EntradaService entradaService;
    private final EncomendaService encomendaService;
    private final VinculoUnidadeService vinculoUnidadeService;

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public PaginaDaUnidadeResponse buscar(String chave) {
        var unidade = unidadeService.buscar(chave);

        return new PaginaDaUnidadeResponse(
                unidadeService.detalhar(unidade),
                entradaService.listarDaUnidade(unidade),
                encomendaService.listarPendentes(unidade),
                encomendaService.listarRetiradas(unidade),
                vinculoUnidadeService.podeExcluir(unidade));
    }
}