package br.com.arautoapi.model.mapper.autorizacao;

import br.com.arautoapi.model.dto.autorizacao.ValidadeRequest;
import br.com.arautoapi.model.dto.autorizacao.ValidadeResponse;
import br.com.arautoapi.model.entity.autorizacao.Validade;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ValidadeMapper {

    ValidadeResponse toResponse(Validade validade);

    Validade toEntity(ValidadeRequest validadeRequest);
}