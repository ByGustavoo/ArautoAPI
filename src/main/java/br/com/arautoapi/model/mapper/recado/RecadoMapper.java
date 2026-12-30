package br.com.arautoapi.model.mapper.recado;

import br.com.arautoapi.model.dto.recado.RecadoRequest;
import br.com.arautoapi.model.dto.recado.RecadoResolvidoResponse;
import br.com.arautoapi.model.dto.recado.RecadoResponse;
import br.com.arautoapi.model.entity.recado.Recado;
import br.com.arautoapi.model.entity.usuario.Usuario;
import br.com.arautoapi.model.mapper.autoria.AutoriaMapper;
import br.com.arautoapi.util.DataUtil;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {DataUtil.class, AutoriaMapper.class})
public interface RecadoMapper {

    @Mapping(target = "autor", source = "recado.autor.nome")
    @Mapping(target = "dataHora", source = "recado.dataCriacao")
    RecadoResponse toResponse(Recado recado, boolean lido);

    @Mapping(target = "autor", source = "recado.autor.nome")
    @Mapping(target = "dataHora", source = "recado.dataCriacao")
    RecadoResolvidoResponse toResolvidoResponse(Recado recado, boolean lido);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "autor", source = "autor")
    @Mapping(target = "texto", source = "recadoRequest.texto")
    @Mapping(target = "categoria", source = "recadoRequest.categoria")
    Recado toEntity(RecadoRequest recadoRequest, Usuario autor);
}