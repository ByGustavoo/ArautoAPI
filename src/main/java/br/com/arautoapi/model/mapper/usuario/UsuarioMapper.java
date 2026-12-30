package br.com.arautoapi.model.mapper.usuario;

import br.com.arautoapi.model.dto.usuario.QuemPodeEntrarResponse;
import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import br.com.arautoapi.model.dto.usuario.UsuarioResponse;
import br.com.arautoapi.model.entity.usuario.Usuario;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {

    UsuarioDTO toDTO(Usuario usuario);

    UsuarioResponse toResponse(UsuarioDTO usuarioDTO);

    QuemPodeEntrarResponse toQuemPodeEntrarResponse(Usuario usuario);
}