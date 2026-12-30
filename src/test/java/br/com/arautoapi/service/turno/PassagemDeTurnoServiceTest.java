package br.com.arautoapi.service.turno;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.enums.PerfilUsuario;
import br.com.arautoapi.enums.TipoPessoa;
import br.com.arautoapi.model.dto.encomenda.EncomendaRequest;
import br.com.arautoapi.model.dto.encomenda.RetiradaRequest;
import br.com.arautoapi.model.dto.entrada.EntradaNegadaRequest;
import br.com.arautoapi.model.dto.entrada.EntradaRequest;
import br.com.arautoapi.model.dto.turno.NumerosDoTurnoResponse;
import br.com.arautoapi.model.dto.unidade.EnderecoUnidadeRequest;
import br.com.arautoapi.repository.turno.TurnoRepository;
import br.com.arautoapi.repository.usuario.UsuarioRepository;
import br.com.arautoapi.service.autorizacao.AutorizacaoService;
import br.com.arautoapi.service.encomenda.EncomendaService;
import br.com.arautoapi.service.entrada.EntradaService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class PassagemDeTurnoServiceTest extends AbstractTest {

    @Autowired
    private TurnoService turnoService;

    @Autowired
    private EntradaService entradaService;

    @Autowired
    private TurnoRepository turnoRepository;

    @Autowired
    private EncomendaService encomendaService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AutorizacaoService autorizacaoService;

    @Autowired
    private PassagemDeTurnoService passagemDeTurnoService;

    @Test
    void buscarTest() {
        var marcos = logado("Marcos Ribeiro");
        turnoRepository.deleteAll();
        turnoRepository.flush();
        turnoService.assumir(buscar(usuarioRepository, usuario -> usuario.getId().equals(marcos.id())));
        movimentar();

        var passagem = passagemDeTurnoService.buscar(marcos);

        Assertions.assertEquals(3, passagem.emAberto().size());
        Assertions.assertEquals("Marcos Ribeiro", passagem.turno().porteiro());
        Assertions.assertEquals(new NumerosDoTurnoResponse(1, 1, 2, 1), passagem.numeros());
        Assertions.assertEquals(encomendaService.listarPendentes().size(), passagem.encomendasPendentes());
        Assertions.assertEquals(autorizacaoService.listarEsperados().size(), passagem.autorizadosPorChegar());
        Assertions.assertTrue(passagem.quemPodeAssumir().stream().allMatch(usuario -> usuario.perfil() == PerfilUsuario.PORTEIRO && !usuario.id().equals(marcos.id())));
    }

    @Test
    void buscarSemNinguemTest() {
        turnoRepository.deleteAll();
        turnoRepository.flush();
        var antes = passagemDeTurnoService.buscar(logado("Helena Prado"));
        movimentar();
        var depois = passagemDeTurnoService.buscar(logado("Helena Prado"));

        Assertions.assertNull(depois.turno());
        Assertions.assertEquals(antes.numeros().entradas() + 1, depois.numeros().entradas());
        Assertions.assertEquals(antes.numeros().encomendasQueChegaram() + 2, depois.numeros().encomendasQueChegaram());
    }

    private void movimentar() {
        var marcos = logado("Marcos Ribeiro");
        var unidade = new EnderecoUnidadeRequest("B", "304", null);
        var encomendaRequest = new EncomendaRequest(unidade, "Renata Dias", null, 1, null);

        entradaService.salvar(new EntradaRequest("Carlos Souza", TipoPessoa.VISITANTE, null, null, null, unidade, "Renata Dias", null), marcos);
        entradaService.salvarNegada(new EntradaNegadaRequest("Edson Falcão", TipoPessoa.VISITANTE, null, null, null, null, "insistiu em entrar"), marcos);
        encomendaService.salvar(encomendaRequest, marcos);
        encomendaService.retirar(encomendaService.salvar(encomendaRequest, marcos).id(), new RetiradaRequest("Pedro Dias"), marcos);
    }
}