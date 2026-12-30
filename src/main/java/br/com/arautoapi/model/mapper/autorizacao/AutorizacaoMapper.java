package br.com.arautoapi.model.mapper.autorizacao;

import br.com.arautoapi.model.dto.autorizacao.AutorizacaoRequest;
import br.com.arautoapi.model.dto.autorizacao.AutorizacaoResponse;
import br.com.arautoapi.model.entity.autoria.Autoria;
import br.com.arautoapi.model.entity.autorizacao.Autorizacao;
import br.com.arautoapi.model.entity.unidade.Unidade;
import br.com.arautoapi.model.entity.usuario.Usuario;
import br.com.arautoapi.model.mapper.autoria.AutoriaMapper;
import br.com.arautoapi.model.mapper.unidade.EnderecoUnidadeMapper;
import br.com.arautoapi.util.DataUtil;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.time.OffsetDateTime;

@Mapper(componentModel = "spring", uses = {DataUtil.class, AutoriaMapper.class, ValidadeMapper.class, EnderecoUnidadeMapper.class})
public interface AutorizacaoMapper {

    @Mapping(target = "entrouEm", source = "entrouEm")
    @Mapping(target = "unidade", source = "autorizacao.unidade.endereco")
    @Mapping(target = "registradaEm", source = "autorizacao.dataCriacao")
    @Mapping(target = "registradaPor", source = "autorizacao.registradaPor.nome")
    AutorizacaoResponse toResponse(Autorizacao autorizacao, OffsetDateTime entrouEm);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "unidade", source = "unidade")
    @Mapping(target = "registradaPor", source = "registradaPor")
    @Mapping(target = "nome", source = "autorizacaoRequest.nome")
    @Mapping(target = "placa", source = "autorizacaoRequest.placa")
    @Mapping(target = "validade", source = "autorizacaoRequest.validade")
    @Mapping(target = "quemPediu", source = "autorizacaoRequest.quemPediu")
    Autorizacao toEntity(AutorizacaoRequest autorizacaoRequest, Unidade unidade, Usuario registradaPor);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "unidade", source = "unidade")
    @Mapping(target = "alteracao", source = "alteracao")
    @Mapping(target = "nome", source = "autorizacaoRequest.nome")
    @Mapping(target = "placa", source = "autorizacaoRequest.placa")
    @Mapping(target = "validade", source = "autorizacaoRequest.validade")
    @Mapping(target = "quemPediu", source = "autorizacaoRequest.quemPediu")
    void atualizar(AutorizacaoRequest autorizacaoRequest, Unidade unidade, Autoria alteracao, @MappingTarget Autorizacao autorizacao);
}