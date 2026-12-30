package br.com.arautoapi.service.usuario;

import br.com.arautoapi.enums.PerfilUsuario;
import br.com.arautoapi.exceptions.PermissaoNegadaException;
import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import br.com.arautoapi.model.entity.usuario.Usuario;
import br.com.arautoapi.repository.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.function.Predicate;

@Service
@RequiredArgsConstructor
public class PermissaoService {

    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public Usuario buscarSindico(UsuarioDTO usuarioLogado) {
        return buscarAtivo(usuarioLogado, usuario -> usuario.getPerfil() == PerfilUsuario.SINDICO);
    }

    @Transactional(readOnly = true)
    public Usuario buscarUsuario(UsuarioDTO usuarioLogado) {
        return buscarAtivo(usuarioLogado, usuario -> true);
    }

    private Usuario buscarAtivo(UsuarioDTO usuarioLogado, Predicate<Usuario> condicao) {
        return usuarioRepository.findByIdAndAtivoTrue(usuarioLogado.id())
                .filter(condicao)
                .orElseThrow(() -> new PermissaoNegadaException("Você não tem permissão para fazer isso!"));
    }
}