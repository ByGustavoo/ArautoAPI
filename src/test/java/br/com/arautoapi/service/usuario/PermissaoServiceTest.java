package br.com.arautoapi.service.usuario;

import br.com.arautoapi.config.AbstractTest;
import br.com.arautoapi.exceptions.PermissaoNegadaException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class PermissaoServiceTest extends AbstractTest {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private PermissaoService permissaoService;

    @Test
    void buscarSindicoTest() {
        Assertions.assertEquals("Helena Prado", permissaoService.buscarSindico(logado("Helena Prado")).getNome());
        Assertions.assertThrows(PermissaoNegadaException.class, () -> permissaoService.buscarSindico(logado("Marcos Ribeiro")));
    }

    @Test
    void buscarUsuarioTest() {
        var marcos = logado("Marcos Ribeiro");
        Assertions.assertEquals("Marcos Ribeiro", permissaoService.buscarUsuario(marcos).getNome());

        usuarioService.desativar(marcos.id(), logado("Helena Prado"));
        Assertions.assertThrows(PermissaoNegadaException.class, () -> permissaoService.buscarUsuario(marcos));
    }
}