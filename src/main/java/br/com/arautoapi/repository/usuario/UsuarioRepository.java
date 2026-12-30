package br.com.arautoapi.repository.usuario;

import br.com.arautoapi.model.entity.usuario.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {

    List<Usuario> findByAtivoTrueOrderByOrdem();

    Optional<Usuario> findByIdAndAtivoTrue(UUID id);
}