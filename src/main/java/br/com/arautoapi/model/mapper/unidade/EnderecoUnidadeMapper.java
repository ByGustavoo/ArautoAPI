package br.com.arautoapi.model.mapper.unidade;

import br.com.arautoapi.model.dto.unidade.EnderecoUnidadeRequest;
import br.com.arautoapi.model.dto.unidade.EnderecoUnidadeResponse;
import br.com.arautoapi.model.entity.unidade.EnderecoUnidade;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface EnderecoUnidadeMapper {

    EnderecoUnidadeResponse toResponse(EnderecoUnidade endereco);

    EnderecoUnidade toEntity(EnderecoUnidadeRequest enderecoUnidadeRequest);
}