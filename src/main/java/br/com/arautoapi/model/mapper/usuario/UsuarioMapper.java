package br.com.arautoapi.model.mapper.usuario;

import br.com.arautoapi.model.dto.acao.UsuarioDoRegistroResponse;
import br.com.arautoapi.model.dto.autoria.AutoriaResponse;
import br.com.arautoapi.model.dto.usuario.QuemPodeEntrarResponse;
import br.com.arautoapi.model.dto.usuario.UsuarioDTO;
import br.com.arautoapi.model.dto.usuario.UsuarioDoSistemaResponse;
import br.com.arautoapi.model.dto.usuario.UsuarioRequest;
import br.com.arautoapi.model.dto.usuario.UsuarioResponse;
import br.com.arautoapi.model.entity.usuario.Usuario;
import br.com.arautoapi.model.mapper.autoria.AutoriaMapper;
import br.com.arautoapi.util.DataUtil;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = {DataUtil.class, AutoriaMapper.class})
public interface UsuarioMapper {

    UsuarioDTO toDTO(Usuario usuario);

    UsuarioResponse toResponse(UsuarioDTO usuarioDTO);

    QuemPodeEntrarResponse toQuemPodeEntrarResponse(Usuario usuario);

    UsuarioDoRegistroResponse toUsuarioDoRegistroResponse(Usuario usuario);

    @Mapping(target = "cadastro", source = "usuario")
    UsuarioDoSistemaResponse toUsuarioDoSistemaResponse(Usuario usuario);

    @Mapping(target = "em", source = "dataCriacao")
    @Mapping(target = "por", source = "cadastradoPor.nome")
    AutoriaResponse toCadastro(Usuario usuario);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "ativo", constant = "true")
    @Mapping(target = "cadastradoPor", source = "autor")
    @Mapping(target = "nome", source = "usuarioRequest.nome")
    @Mapping(target = "turno", source = "usuarioRequest.turno")
    @Mapping(target = "perfil", source = "usuarioRequest.perfil")
    @Mapping(target = "cargo", source = "usuarioRequest.perfil.cargo")
    Usuario toEntity(UsuarioRequest usuarioRequest, Usuario autor);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "nome", source = "nome")
    @Mapping(target = "turno", source = "turno")
    @Mapping(target = "perfil", source = "perfil")
    void atualizar(UsuarioRequest usuarioRequest, @MappingTarget Usuario usuario);
}