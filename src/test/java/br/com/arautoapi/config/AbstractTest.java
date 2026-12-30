package br.com.arautoapi.config;

import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import br.com.arautoapi.model.mapper.usuario.UsuarioMapper;
import br.com.arautoapi.repository.usuario.UsuarioRepository;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.function.Predicate;

@Transactional
@ActiveProfiles("test")
@Import(value = TestDataBaseConfig.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public abstract class AbstractTest {

    @Autowired
    private UsuarioMapper usuarioMapper;

    @Autowired
    private UsuarioRepository usuariosDoTeste;

    protected UsuarioDTO logado(String nome) {
        return usuarioMapper.toDTO(buscar(usuariosDoTeste, usuario -> usuario.getNome().equals(nome)));
    }

    protected <T> T buscar(JpaRepository<T, UUID> repository, Predicate<T> filtro) {
        return repository.findAll()
                .stream()
                .filter(filtro)
                .findFirst()
                .orElseThrow();
    }
}