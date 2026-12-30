package br.com.arautoapi.model.mapper.usuario;

import br.com.arautoapi.model.dto.autoria.AutoriaResponse;
import br.com.arautoapi.model.dto.usuario.QuemPodeEntrarResponse;
import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import br.com.arautoapi.model.dto.usuario.UsuarioDoSistemaResponse;
import br.com.arautoapi.model.dto.usuario.UsuarioResponse;
import br.com.arautoapi.model.entity.usuario.Usuario;
import br.com.arautoapi.model.mapper.autoria.AutoriaMapper;
import br.com.arautoapi.util.DataUtil;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {DataUtil.class, AutoriaMapper.class})
public interface UsuarioMapper {

    UsuarioDTO toDTO(Usuario usuario);

    UsuarioResponse toResponse(UsuarioDTO usuarioDTO);

    QuemPodeEntrarResponse toQuemPodeEntrarResponse(Usuario usuario);

    @Mapping(target = "cadastro", source = "usuario")
    UsuarioDoSistemaResponse toUsuarioDoSistemaResponse(Usuario usuario);

    @Mapping(target = "em", source = "dataCriacao")
    @Mapping(target = "por", source = "cadastradoPor.nome")
    AutoriaResponse toCadastro(Usuario usuario);
}