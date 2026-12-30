package br.com.arautoapi.config;

import br.com.arautoapi.enums.TipoPessoa;
import br.com.arautoapi.model.dto.encomenda.EncomendaRequest;
import br.com.arautoapi.model.dto.entrada.EntradaNegadaRequest;
import br.com.arautoapi.model.dto.entrada.EntradaRequest;
import br.com.arautoapi.model.dto.relatorio.PeriodoDTO;
import br.com.arautoapi.model.dto.unidade.EnderecoUnidadeRequest;
import br.com.arautoapi.repository.encomenda.EncomendaRepository;
import br.com.arautoapi.repository.entrada.EntradaRepository;
import br.com.arautoapi.service.encomenda.EncomendaService;
import br.com.arautoapi.service.entrada.EntradaService;
import br.com.arautoapi.util.DataUtil;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.OffsetDateTime;
import java.util.UUID;

public abstract class AbstractMovimentoTest extends AbstractTest {

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private EntradaService entradaService;

    @Autowired
    private EncomendaService encomendaService;

    @Autowired
    private EntradaRepository entradaRepository;

    @Autowired
    private EncomendaRepository encomendaRepository;

    @BeforeEach
    void apagarMovimento() {
        entradaRepository.deleteAll();
        encomendaRepository.deleteAll();
        entityManager.flush();
    }

    protected void entrar(TipoPessoa tipo, EnderecoUnidadeRequest unidade, OffsetDateTime em) {
        var entradaRequest = new EntradaRequest("Carlos Souza", tipo, null, null, null, unidade, "Renata Dias", null);

        mudarData("entradas", entradaService.salvar(entradaRequest, logado("Marcos Ribeiro")).id(), em);
    }

    protected void negar(String nome, OffsetDateTime em) {
        var entradaNegadaRequest = new EntradaNegadaRequest(nome, TipoPessoa.VISITANTE, null, null, null, null, "insistiu em entrar");

        mudarData("entradas", entradaService.salvarNegada(entradaNegadaRequest, logado("Marcos Ribeiro")).id(), em);
    }

    protected void receber(EnderecoUnidadeRequest unidade, OffsetDateTime em) {
        var encomendaRequest = new EncomendaRequest(unidade, "Renata Dias", null, 3, null);

        mudarData("encomendas", encomendaService.salvar(encomendaRequest, logado("Marcos Ribeiro")).id(), em);
    }

    protected OffsetDateTime inicioDe(int diasAtras) {
        return DataUtil.inicioDoDia(DataUtil.hoje().minusDays(diasAtras));
    }

    protected PeriodoDTO periodo(int inicio, int fim) {
        return new PeriodoDTO(DataUtil.hoje().minusDays(inicio), DataUtil.hoje().minusDays(fim));
    }

    private void mudarData(String tabela, UUID id, OffsetDateTime em) {
        entityManager.flush();
        entityManager.createNativeQuery("UPDATE arauto." + tabela + " SET data_criacao = :em WHERE id = :id")
                .setParameter("em", em)
                .setParameter("id", id)
                .executeUpdate();
        entityManager.clear();
    }
}