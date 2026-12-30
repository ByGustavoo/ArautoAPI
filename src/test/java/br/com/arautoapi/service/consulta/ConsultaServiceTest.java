package br.com.arautoapi.service.consulta;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.enums.StatusConsulta;
import br.com.arautoapi.enums.TipoPessoa;
import br.com.arautoapi.enums.TipoValidade;
import br.com.arautoapi.model.dto.autorizacao.AutorizacaoRequest;
import br.com.arautoapi.model.dto.autorizacao.ValidadeRequest;
import br.com.arautoapi.model.dto.consulta.PessoaConsultadaResponse;
import br.com.arautoapi.model.dto.entrada.EntradaRequest;
import br.com.arautoapi.model.dto.unidade.EnderecoUnidadeRequest;
import br.com.arautoapi.service.autorizacao.AutorizacaoService;
import br.com.arautoapi.service.entrada.EntradaService;
import br.com.arautoapi.util.DataUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.UUID;

@SpringBootTest
class ConsultaServiceTest extends AbstractTest {

    @Autowired
    private EntradaService entradaService;

    @Autowired
    private ConsultaService consultaService;

    @Autowired
    private AutorizacaoService autorizacaoService;

    @Test
    void consultarVisitanteTest() {
        entradaService.salvar(entrada("Zuleica Antunes", "ABC1D23", null), logado("Marcos Ribeiro"));

        var consulta = consultaService.consultar("zul ant");
        var pessoa = consulta.pessoas().getFirst();

        Assertions.assertTrue(consulta.encontrou());
        Assertions.assertEquals(1, pessoa.visitas().size());
        Assertions.assertEquals("2304", pessoa.destino().ramal());
        Assertions.assertEquals("12.345.678-9", pessoa.documento());
        Assertions.assertEquals(StatusConsulta.CONHECIDO, pessoa.status());
        Assertions.assertEquals("visitante-zuleica-antunes", pessoa.id());
        Assertions.assertEquals("Renata Dias", pessoa.visitas().getFirst().morador());
        Assertions.assertEquals(pessoa, consultaService.consultar("abc-1d2").pessoas().getFirst());
    }

    @Test
    void consultarMoradorTest() {
        var pessoas = consultaService.consultar("QNX3C58").pessoas();

        Assertions.assertEquals(1, pessoas.size());
        Assertions.assertEquals("QNX3C58", pessoas.getFirst().placa());
        Assertions.assertEquals(2, pessoas.getFirst().visitas().size());
        Assertions.assertEquals(1, pessoas.getFirst().encomendas().size());
        Assertions.assertEquals(StatusConsulta.MORADOR, pessoas.getFirst().status());
        Assertions.assertEquals("morador-b-304-renata-dias", pessoas.getFirst().id());
        Assertions.assertNull(buscarPeloNome("Pedro Dias").placa());
    }

    @Test
    void consultarBloqueadoTest() {
        var edson = buscarPeloNome("edson falcao");
        var semNome = consultaService.consultar("KZP4410").pessoas().getFirst();

        Assertions.assertEquals(StatusConsulta.BLOQUEADO, edson.status());
        Assertions.assertEquals("GHT-5031", edson.bloqueio().placa());
        Assertions.assertEquals("Pessoa não identificada", semNome.nome());
        Assertions.assertEquals("visitante-pessoa-nao-identificada-kzp4410", semNome.id());
        Assertions.assertTrue(consultaService.consultar("identificada").pessoas().isEmpty());
    }

    @Test
    void consultarParecidaTest() {
        var consulta = consultaService.consultar("Edsom Falcao");

        Assertions.assertFalse(consulta.encontrou());
        Assertions.assertEquals("Edson Falcão", consulta.pessoas().getFirst().nome());
        Assertions.assertTrue(consultaService.consultar("Xyzw").pessoas().isEmpty());
    }

    @Test
    void consultarOrdemTest() {
        autorizar("Edson Zanetti");
        entradaService.salvar(entrada("Edson Alves", null, null), logado("Marcos Ribeiro"));

        var nomes = consultaService.consultar("edson").pessoas().stream().map(PessoaConsultadaResponse::nome).toList();

        Assertions.assertEquals(List.of("Edson Falcão", "Edson Zanetti", "Edson Alves"), nomes.subList(0, 3));
    }

    @Test
    void buscarPessoaTest() {
        Assertions.assertTrue(consultaService.buscarPessoa("Edson").isEmpty());
        Assertions.assertTrue(consultaService.buscarPessoa("Renata Dias").isEmpty());
        Assertions.assertTrue(consultaService.buscarPessoa("Pessoa não identificada").isEmpty());
        Assertions.assertEquals("Edson Falcão", consultaService.buscarPessoa("EDSON FALCAO").orElseThrow().nome());
    }

    @Test
    void buscarPessoaAutorizadaTest() {
        var id = autorizar("Zuleica Antunes");
        var pessoa = consultaService.buscarPessoaAutorizada(id).orElseThrow();

        Assertions.assertEquals(id, pessoa.autorizacao().id());
        Assertions.assertEquals("2304", pessoa.destino().ramal());
        Assertions.assertEquals(StatusConsulta.AUTORIZADO, pessoa.status());

        autorizacaoService.deletar(id, logado("Marcos Ribeiro"));
        Assertions.assertTrue(consultaService.buscarPessoaAutorizada(id).isEmpty());
    }

    private PessoaConsultadaResponse buscarPeloNome(String nome) {
        return consultaService.consultar(nome).pessoas().getFirst();
    }

    private UUID autorizar(String nome) {
        var validade = new ValidadeRequest(TipoValidade.UM_DIA, DataUtil.hoje(), null, null, null);
        var autorizacaoRequest = new AutorizacaoRequest(nome, null, new EnderecoUnidadeRequest("B", "304", null), "Renata Dias", validade);

        return autorizacaoService.salvar(autorizacaoRequest, logado("Marcos Ribeiro")).id();
    }

    private EntradaRequest entrada(String nome, String placa, UUID idAutorizacao) {
        return new EntradaRequest(nome, TipoPessoa.VISITANTE, null, placa, "12.345.678-9", new EnderecoUnidadeRequest("B", "304", null), "Renata Dias", idAutorizacao);
    }
}