package br.com.arautoapi.model.mapper.turno;

import br.com.arautoapi.model.dto.turno.TurnoResponse;
import br.com.arautoapi.model.entity.turno.Turno;
import br.com.arautoapi.model.entity.usuario.Usuario;
import br.com.arautoapi.util.DataUtil;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.OffsetDateTime;

@Mapper(componentModel = "spring", uses = DataUtil.class)
public interface TurnoMapper {

    @Mapping(target = "idPorteiro", source = "porteiro.id")
    @Mapping(target = "porteiro", source = "porteiro.nome")
    TurnoResponse toResponse(Turno turno);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "inicio", source = "inicio")
    @Mapping(target = "porteiro", source = "porteiro")
    Turno toEntity(Usuario porteiro, OffsetDateTime inicio);
}