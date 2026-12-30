package br.com.arautoapi.model.mapper.unidade;

import br.com.arautoapi.model.dto.unidade.MoradorRequest;
import br.com.arautoapi.model.dto.unidade.MoradorResponse;
import br.com.arautoapi.model.dto.unidade.TitularRequest;
import br.com.arautoapi.model.entity.unidade.Morador;
import br.com.arautoapi.model.entity.unidade.Unidade;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface MoradorMapper {

    MoradorResponse toResponse(Morador morador);

    MoradorRequest toRequest(TitularRequest titularRequest, boolean titular);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "unidade", source = "unidade")
    @Mapping(target = "nome", source = "moradorRequest.nome")
    @Mapping(target = "titular", source = "moradorRequest.titular")
    @Mapping(target = "telefone", source = "moradorRequest.telefone")
    Morador toEntity(MoradorRequest moradorRequest, Unidade unidade);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "nome", source = "nome")
    @Mapping(target = "telefone", source = "telefone")
    void atualizar(MoradorRequest moradorRequest, @MappingTarget Morador morador);
}