package br.com.arautoapi.repository.usuario;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.enums.PerfilUsuario;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class UsuarioRepositoryTest extends AbstractTest {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void existsByPerfilTest() {
        Assertions.assertDoesNotThrow(() -> usuarioRepository.existsByPerfil(PerfilUsuario.SINDICO));
    }

    @Test
    void findByUsuarioAndAtivoTrueTest() {
        Assertions.assertDoesNotThrow(() -> usuarioRepository.findByUsuarioAndAtivoTrue("marcos.ribeiro"));
    }
}