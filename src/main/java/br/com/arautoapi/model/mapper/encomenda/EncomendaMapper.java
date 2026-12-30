package br.com.arautoapi.model.mapper.encomenda;

import br.com.arautoapi.model.dto.encomenda.EncomendaPendenteResponse;
import br.com.arautoapi.model.dto.encomenda.EncomendaRequest;
import br.com.arautoapi.model.dto.encomenda.EncomendaResponse;
import br.com.arautoapi.model.dto.encomenda.RetiradaRequest;
import br.com.arautoapi.model.dto.encomenda.RetiradaResponse;
import br.com.arautoapi.model.entity.autoria.Autoria;
import br.com.arautoapi.model.entity.encomenda.Encomenda;
import br.com.arautoapi.model.entity.unidade.Unidade;
import br.com.arautoapi.model.entity.usuario.Usuario;
import br.com.arautoapi.model.mapper.unidade.EnderecoUnidadeMapper;
import br.com.arautoapi.util.DataUtil;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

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

    @Mapping(target = "chegada", source = "dataCriacao")
    @Mapping(target = "unidade", source = "unidade.endereco")
    @Mapping(target = "recebidaPor", source = "recebidaPor.nome")
    EncomendaResponse toResponse(Encomenda encomenda);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "unidade", source = "unidade")
    @Mapping(target = "recebidaPor", source = "recebidaPor")
    @Mapping(target = "volumes", source = "encomendaRequest.volumes")
    @Mapping(target = "descricao", source = "encomendaRequest.descricao")
    @Mapping(target = "destinatario", source = "encomendaRequest.destinatario")
    @Mapping(target = "transportadora", source = "encomendaRequest.transportadora")
    Encomenda toEntity(EncomendaRequest encomendaRequest, Unidade unidade, Usuario recebidaPor);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "retiradaEm", source = "entrega.em")
    @Mapping(target = "entreguePor", source = "entrega.por")
    @Mapping(target = "retiradaPor", source = "retiradaRequest.retiradaPor")
    void retirar(RetiradaRequest retiradaRequest, Autoria entrega, @MappingTarget Encomenda encomenda);
}