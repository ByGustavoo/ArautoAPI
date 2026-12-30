package br.com.arautoapi.model.mapper.unidade;

import br.com.arautoapi.model.dto.unidade.AtualizarUnidadeRequest;
import br.com.arautoapi.model.dto.unidade.UnidadeDaListaResponse;
import br.com.arautoapi.model.dto.unidade.UnidadeRequest;
import br.com.arautoapi.model.dto.unidade.UnidadeResponse;
import br.com.arautoapi.model.entity.unidade.Morador;
import br.com.arautoapi.model.entity.unidade.Unidade;
import br.com.arautoapi.model.entity.unidade.Veiculo;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring", uses = {MoradorMapper.class, VeiculoMapper.class, EnderecoUnidadeMapper.class})
public interface UnidadeMapper {

    @Mapping(target = "unidade", source = "unidade.endereco")
    UnidadeResponse toResponse(Unidade unidade, List<Morador> moradores, List<Veiculo> veiculos);

    UnidadeDaListaResponse toUnidadeDaListaResponse(UnidadeResponse unidadeResponse, int encomendasPendentes);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "chave", source = "chave")
    @Mapping(target = "vagas", source = "unidadeRequest.vagas")
    @Mapping(target = "ramal", source = "unidadeRequest.ramal")
    @Mapping(target = "endereco", source = "unidadeRequest.unidade")
    Unidade toEntity(UnidadeRequest unidadeRequest, String chave);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "ramal", source = "ramal")
    @Mapping(target = "vagas", source = "vagas")
    void atualizar(AtualizarUnidadeRequest atualizarUnidadeRequest, @MappingTarget Unidade unidade);
}