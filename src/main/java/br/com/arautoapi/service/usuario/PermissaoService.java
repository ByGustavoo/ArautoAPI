package br.com.arautoapi.service.usuario;

import br.com.arautoapi.enums.PerfilUsuario;
import br.com.arautoapi.exceptions.PermissaoNegadaException;
import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import br.com.arautoapi.model.entity.usuario.Usuario;
import br.com.arautoapi.repository.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PermissaoService {

    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public Usuario buscarSindico(UsuarioDTO usuarioLogado) {
        return usuarioRepository.findByIdAndAtivoTrue(usuarioLogado.id())
                .filter(usuario -> usuario.getPerfil() == PerfilUsuario.SINDICO)
                .orElseThrow(() -> new PermissaoNegadaException("Você não tem permissão para fazer isso!"));
    }
}