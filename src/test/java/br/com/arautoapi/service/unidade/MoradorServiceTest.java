package br.com.arautoapi.service.unidade;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.exceptions.MoradorNaoEncontradoException;
import br.com.arautoapi.exceptions.MoradorRepetidoException;
import br.com.arautoapi.exceptions.TitularObrigatorioException;
import br.com.arautoapi.model.dto.unidade.MoradorRequest;
import br.com.arautoapi.model.dto.unidade.MoradorResponse;
import br.com.arautoapi.model.dto.unidade.RemocaoDeMoradorDTO;
import br.com.arautoapi.model.dto.unidade.UnidadeResponse;
import br.com.arautoapi.model.entity.acao.Acao;
import br.com.arautoapi.repository.acao.AcaoRepository;
import br.com.arautoapi.repository.unidade.MoradorRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.UUID;

@SpringBootTest
class MoradorServiceTest extends AbstractTest {

    @Autowired
    private AcaoRepository acaoRepository;

    @Autowired
    private MoradorService moradorService;

    @Autowired
    private UnidadeService unidadeService;

    @Autowired
    private MoradorRepository moradorRepository;

    @BeforeEach
    void setUp() {
        acaoRepository.deleteAll();
    }

    @Test
    void salvarTest() {
        var unidade = moradorService.salvar("b-304", new MoradorRequest("Nina Dias", null, false), logado("Helena Prado"));

        Assertions.assertEquals(List.of("Renata Dias", "Pedro Dias", "Alice Dias", "Nina Dias"), nomes(unidade));
        conferirAcao("Adicionou o cadastro de", "Nina Dias");
        Assertions.assertThrows(MoradorRepetidoException.class, () -> moradorService.salvar("b-304", new MoradorRequest("nina días", null, false), logado("Helena Prado")));
    }

    @Test
    void salvarTitularTest() {
        var unidade = moradorService.salvar("b-304", new MoradorRequest("Nina Dias", null, true), logado("Helena Prado"));

        Assertions.assertEquals(List.of("Nina Dias", "Renata Dias", "Pedro Dias", "Alice Dias"), nomes(unidade));
        Assertions.assertEquals(1, unidade.moradores().stream().filter(MoradorResponse::titular).count());
    }

    @Test
    void salvarPrimeiroMoradorTest() {
        var unidade = moradorService.salvar("a-104", new MoradorRequest("Nina Dias", null, false), logado("Helena Prado"));

        Assertions.assertTrue(unidade.moradores().getFirst().titular());
    }

    @Test
    void atualizarTest() {
        var helena = logado("Helena Prado");

        moradorService.atualizar("b-304", id("Pedro Dias"), new MoradorRequest("Pedro Dias", "(11) 90000-0009", false), helena);
        conferirAcao("Mudou o telefone de", "Pedro Dias");

        var unidade = moradorService.atualizar("b-304", id("Alice Dias"), new MoradorRequest("Alice Dias", null, true), helena);
        Assertions.assertEquals(List.of("Alice Dias", "Renata Dias", "Pedro Dias"), nomes(unidade));
        conferirAcao("Editou o cadastro de", "Alice Dias");
    }

    @Test
    void atualizarTitularSemOutroTest() {
        var unidade = moradorService.atualizar("b-304", id("Renata Dias"), new MoradorRequest("Renata Dias Lima", null, false), logado("Helena Prado"));

        Assertions.assertTrue(unidade.moradores().getFirst().titular());
        Assertions.assertEquals("Renata Dias Lima", unidade.moradores().getFirst().nome());
    }

    @Test
    void atualizarRecusadoTest() {
        var helena = logado("Helena Prado");

        Assertions.assertThrows(MoradorNaoEncontradoException.class, () -> moradorService.atualizar("b-304", id("Olívia Ramos"), new MoradorRequest("Olívia Ramos", null, false), helena));
        Assertions.assertThrows(MoradorRepetidoException.class, () -> moradorService.atualizar("b-304", id("Pedro Dias"), new MoradorRequest("Alice Dias", null, false), helena));
    }

    @Test
    void deletarTest() {
        var helena = logado("Helena Prado");
        var renata = id("Renata Dias");

        Assertions.assertThrows(TitularObrigatorioException.class, () -> moradorService.deletar(new RemocaoDeMoradorDTO("b-304", renata, null), helena));
        Assertions.assertThrows(TitularObrigatorioException.class, () -> moradorService.deletar(new RemocaoDeMoradorDTO("b-304", renata, renata), helena));

        moradorService.deletar(new RemocaoDeMoradorDTO("b-304", renata, id("Alice Dias")), helena);
        Assertions.assertEquals(List.of("Alice Dias", "Pedro Dias"), nomes(unidadeService.detalhar(unidadeService.buscar("b-304"))));
        conferirAcao("Removeu o cadastro de", "Renata Dias");
    }

    @Test
    void deletarUltimoTest() {
        moradorService.deletar(new RemocaoDeMoradorDTO("a-103", id("Davi Fontes"), null), logado("Helena Prado"));

        Assertions.assertTrue(unidadeService.detalhar(unidadeService.buscar("a-103")).moradores().isEmpty());
    }

    private UUID id(String nome) {
        return buscar(moradorRepository, morador -> morador.getNome().equals(nome)).getId();
    }

    private List<String> nomes(UnidadeResponse unidade) {
        return unidade.moradores().stream().map(MoradorResponse::nome).toList();
    }

    private void conferirAcao(String descricao, String alvo) {
        var acao = buscar(acaoRepository, Acao.class::isInstance);

        Assertions.assertEquals(alvo, acao.getAlvo());
        Assertions.assertEquals(descricao, acao.getDescricao());
        Assertions.assertEquals("304", acao.getUnidade().getApartamento());
        acaoRepository.deleteAll();
    }
}