package br.com.arautoapi.model.mapper.usuario;

import br.com.arautoapi.model.dto.usuario.UsuarioResponseDTO;
import br.com.arautoapi.model.entity.usuario.Usuario;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {

    UsuarioResponseDTO toDTO(Usuario usuario);
}