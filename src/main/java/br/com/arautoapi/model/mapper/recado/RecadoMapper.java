package br.com.arautoapi.model.mapper.recado;

import br.com.arautoapi.model.dto.recado.RecadoResponse;
import br.com.arautoapi.model.entity.recado.Recado;
import br.com.arautoapi.util.DataUtil;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = DataUtil.class)
public interface RecadoMapper {

    @Mapping(target = "autor", source = "recado.autor.nome")
    @Mapping(target = "dataHora", source = "recado.dataCriacao")
    RecadoResponse toResponse(Recado recado, boolean lido);
}