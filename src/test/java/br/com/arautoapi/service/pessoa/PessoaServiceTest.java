package br.com.arautoapi.service.pessoa;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.enums.TipoPessoa;
import br.com.arautoapi.model.dto.consulta.VisitanteDTO;
import br.com.arautoapi.model.entity.entrada.Entrada;
import br.com.arautoapi.repository.pessoa.PessoaRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class PessoaServiceTest extends AbstractTest {

    @Autowired
    private PessoaService pessoaService;

    @Autowired
    private PessoaRepository pessoaRepository;

    @Test
    void listarVisitantesTest() {
        var visitantes = pessoaService.listarVisitantes();

        Assertions.assertEquals(visitantes.size(), visitantes.stream().map(VisitanteDTO::chave).distinct().count());
        Assertions.assertTrue(visitantes.stream().anyMatch(visitante -> !visitante.temNome()));
    }

    @Test
    void buscarVisitanteTest() {
        Assertions.assertTrue(pessoaService.buscarVisitante("Ninguém com esse nome").isEmpty());
        Assertions.assertEquals("GHT-5031", pessoaService.buscarVisitante("edson falcao").orElseThrow().placa());
    }

    @Test
    void guardarTest() {
        pessoaService.guardar(entrada("Zuleica Antunes", null, null), null);
        pessoaService.guardar(entrada("ZULEICA ANTUNES", "ABC1D23", "iFood"), "123");
        pessoaService.guardar(entrada("Zuleica Antunes", "XYZ9Z99", null), "999");
        pessoaService.guardar(entrada("Pessoa não identificada", "KZP4410", null), null);

        var pessoa = pessoaRepository.findByNomeBusca("zuleica antunes").orElseThrow();
        Assertions.assertEquals("123", pessoa.getDocumento());
        Assertions.assertEquals("iFood", pessoa.getEmpresa());
        Assertions.assertEquals("ABC1D23", pessoa.getPlaca());
        Assertions.assertEquals("Zuleica Antunes", pessoa.getNome());
        Assertions.assertTrue(pessoaRepository.findByNomeBusca("pessoa nao identificada").isEmpty());
    }

    private Entrada entrada(String nome, String placa, String empresa) {
        var entrada = new Entrada();

        entrada.setNome(nome);
        entrada.setPlaca(placa);
        entrada.setEmpresa(empresa);
        entrada.setTipo(TipoPessoa.ENTREGADOR);

        return entrada;
    }
}