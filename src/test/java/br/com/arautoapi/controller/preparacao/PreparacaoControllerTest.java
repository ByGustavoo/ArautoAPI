package br.com.arautoapi.controller.preparacao;

import br.com.arautoapi.config.AbstractControllerTest;
import br.com.arautoapi.repository.condominio.CondominioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class PreparacaoControllerTest extends AbstractControllerTest {

    private String salvarPreparacaoRequest;

    @Autowired
    private CondominioRepository condominioRepository;

    @BeforeEach
    void setUp() throws IOException {
        if (salvarPreparacaoRequest == null) {
            salvarPreparacaoRequest = new String(Files.readAllBytes(Paths.get("src/test/resources/requests/preparacao/salvarPreparacaoRequest.json")));
        }
    }

    @Test
    void salvarPreparacaoTest() throws Exception {
        condominioRepository.deleteAll();
        condominioRepository.flush();

        enviarPost("/v1/preparacao", salvarPreparacaoRequest)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.preparado").value(true))
                .andExpect(jsonPath("$.usuario").value(nullValue()));

        enviarPost("/v1/preparacao", salvarPreparacaoRequest)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("O sistema já foi preparado!"));
    }

    @Test
    void salvarPreparacaoIncompletaTest() throws Exception {
        condominioRepository.deleteAll();
        condominioRepository.flush();

        enviarPost("/v1/preparacao", salvarPreparacaoRequest.replace("\"Clara Nunes\"", ""))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("Informe pelo menos um síndico!"));

        enviarPost("/v1/preparacao", salvarPreparacaoRequest.replace("Davi Rocha", "clara nunes"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Este nome já foi colocado!"));
    }
}