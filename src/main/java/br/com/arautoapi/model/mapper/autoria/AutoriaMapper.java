package br.com.arautoapi.model.mapper.autoria;

import br.com.arautoapi.model.dto.autoria.AutoriaResponse;
import br.com.arautoapi.model.entity.autoria.Autoria;
import br.com.arautoapi.util.DataUtil;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = DataUtil.class)
public interface AutoriaMapper {

    @Mapping(target = "por", source = "por.nome")
    AutoriaResponse toResponse(Autoria autoria);
}