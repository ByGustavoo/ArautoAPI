package br.com.arautoapi.repository.usuario;

import br.com.arautoapi.enums.PerfilUsuario;
import br.com.arautoapi.model.entity.usuario.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {

    boolean existsByPerfil(PerfilUsuario perfil);

    Optional<Usuario> findByUsuarioAndAtivoTrue(String usuario);
}