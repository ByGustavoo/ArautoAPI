package br.com.arautoapi.controller.unidade;

import br.com.arautoapi.config.AbstractControllerTest;
import br.com.arautoapi.repository.unidade.VeiculoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class VeiculoControllerTest extends AbstractControllerTest {

    @Autowired
    private VeiculoRepository veiculoRepository;

    @Test
    void salvarVeiculoTest() throws Exception {
        var request = lerRequest("unidade/salvarVeiculoRequest.json");

        enviarPost("/v1/unidades/b-304/veiculos", request, entrarComo("Helena Prado")).andExpect(status().isCreated());
        enviarPost("/v1/unidades/b-304/veiculos", request, entrarComo("Helena Prado")).andExpect(status().isConflict());
        enviarPost("/v1/unidades/b-304/veiculos", request, entrarComo("Marcos Ribeiro")).andExpect(status().isForbidden());
    }

    @Test
    void atualizarVeiculoTest() throws Exception {
        enviarPut("/v1/unidades/b-304/veiculos/" + id(), lerRequest("unidade/atualizarVeiculoRequest.json"), entrarComo("Helena Prado"))
                .andExpect(status().isOk());
    }

    @Test
    void deletarVeiculoTest() throws Exception {
        testDelete("/v1/unidades/b-304/veiculos/" + id(), entrarComo("Helena Prado"));
    }

    private UUID id() {
        return buscar(veiculoRepository, veiculo -> veiculo.getPlaca().equals("QNX3C58")).getId();
    }
}