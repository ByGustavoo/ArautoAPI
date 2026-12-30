package br.com.arautoapi.repository.usuario;

import br.com.arautoapi.config.AbstractTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

@SpringBootTest
class UsuarioRepositoryTest extends AbstractTest {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void findByAtivoTrueOrderByOrdemTest() {
        Assertions.assertDoesNotThrow(() -> usuarioRepository.findByAtivoTrueOrderByOrdem());
    }

    @Test
    void travarTest() {
        Assertions.assertDoesNotThrow(() -> usuarioRepository.travar());
    }

    @Test
    void findAllComNomesAnterioresByTest() {
        Assertions.assertDoesNotThrow(() -> usuarioRepository.findAllComNomesAnterioresBy());
    }

    @Test
    void findAllByOrderByAtivoDescPerfilDescOrdemTest() {
        Assertions.assertDoesNotThrow(() -> usuarioRepository.findAllByOrderByAtivoDescPerfilDescOrdem());
    }

    @Test
    void findByIdAndAtivoTrueTest() {
        Assertions.assertDoesNotThrow(() -> usuarioRepository.findByIdAndAtivoTrue(UUID.randomUUID()));
    }
}