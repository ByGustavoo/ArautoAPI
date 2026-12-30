package br.com.arautoapi.model.mapper.encomenda;

import br.com.arautoapi.model.dto.encomenda.EncomendaPendenteResponse;
import br.com.arautoapi.model.dto.encomenda.RetiradaResponse;
import br.com.arautoapi.model.entity.encomenda.Encomenda;
import br.com.arautoapi.model.mapper.unidade.EnderecoUnidadeMapper;
import br.com.arautoapi.util.DataUtil;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {DataUtil.class, EnderecoUnidadeMapper.class})
public interface EncomendaMapper {

    @Mapping(target = "chegada", source = "encomenda.dataCriacao")
    @Mapping(target = "ramal", source = "encomenda.unidade.ramal")
    @Mapping(target = "unidade", source = "encomenda.unidade.endereco")
    @Mapping(target = "recebidaPor", source = "encomenda.recebidaPor.nome")
    EncomendaPendenteResponse toPendenteResponse(Encomenda encomenda, int diasParada);

    @Mapping(target = "chegada", source = "encomenda.dataCriacao")
    @Mapping(target = "ramal", source = "encomenda.unidade.ramal")
    @Mapping(target = "unidade", source = "encomenda.unidade.endereco")
    @Mapping(target = "recebidaPor", source = "encomenda.recebidaPor.nome")
    @Mapping(target = "entreguePor", source = "encomenda.entreguePor.nome")
    RetiradaResponse toRetiradaResponse(Encomenda encomenda, int diasParada);
}