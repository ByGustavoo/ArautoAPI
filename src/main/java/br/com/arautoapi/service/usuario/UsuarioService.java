package br.com.arautoapi.service.usuario;

import br.com.arautoapi.model.dto.usuario.QuemPodeEntrarResponse;
import br.com.arautoapi.model.mapper.usuario.UsuarioMapper;
import br.com.arautoapi.repository.usuario.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioMapper usuarioMapper;
    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public List<QuemPodeEntrarResponse> listarQuemPodeEntrar() {
        return usuarioRepository.findByAtivoTrueOrderByOrdem()
                .stream()
                .map(usuarioMapper::toQuemPodeEntrarResponse)
                .toList();
    }
}