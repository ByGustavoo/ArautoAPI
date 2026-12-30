package br.com.arautoapi.model.mapper.unidade;

import br.com.arautoapi.model.dto.unidade.VeiculoRequest;
import br.com.arautoapi.model.dto.unidade.VeiculoResponse;
import br.com.arautoapi.model.entity.unidade.Unidade;
import br.com.arautoapi.model.entity.unidade.Veiculo;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface VeiculoMapper {

    VeiculoResponse toResponse(Veiculo veiculo);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "unidade", source = "unidade")
    @Mapping(target = "cor", source = "veiculoRequest.cor")
    @Mapping(target = "placa", source = "veiculoRequest.placa")
    @Mapping(target = "modelo", source = "veiculoRequest.modelo")
    Veiculo toEntity(VeiculoRequest veiculoRequest, Unidade unidade);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "cor", source = "cor")
    @Mapping(target = "placa", source = "placa")
    @Mapping(target = "modelo", source = "modelo")
    void atualizar(VeiculoRequest veiculoRequest, @MappingTarget Veiculo veiculo);
}