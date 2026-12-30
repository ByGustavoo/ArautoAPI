package br.com.arautoapi.service.usuario;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.enums.PerfilUsuario;
import br.com.arautoapi.repository.usuario.UsuarioRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.util.ReflectionTestUtils;

@SpringBootTest
class PrimeiroSindicoServiceTest extends AbstractTest {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PrimeiroSindicoService primeiroSindicoService;

    @Test
    void runTest() {
        var quantos = usuarioRepository.count();

        Assertions.assertDoesNotThrow(() -> primeiroSindicoService.run(new DefaultApplicationArguments()));
        Assertions.assertEquals(quantos, usuarioRepository.count());
    }

    @Test
    void runSemSindicoTest() {
        usuarioRepository.deleteAll();
        Assertions.assertThrows(IllegalStateException.class, () -> primeiroSindicoService.run(new DefaultApplicationArguments()));

        preencher("Clara Nunes", "clara.nunes", "ponte-1937");
        Assertions.assertDoesNotThrow(() -> primeiroSindicoService.run(new DefaultApplicationArguments()));
        preencher("", "", "");

        var clara = usuarioRepository.findByUsuarioAndAtivoTrue("clara.nunes").orElseThrow();
        Assertions.assertTrue(clara.isSenhaProvisoria());
        Assertions.assertEquals(PerfilUsuario.SINDICO, clara.getPerfil());
        Assertions.assertNotEquals("ponte-1937", clara.getSenha());
    }

    private void preencher(String nome, String usuario, String senhaProvisoria) {
        ReflectionTestUtils.setField(primeiroSindicoService, "nome", nome);
        ReflectionTestUtils.setField(primeiroSindicoService, "usuario", usuario);
        ReflectionTestUtils.setField(primeiroSindicoService, "senhaProvisoria", senhaProvisoria);
    }
}