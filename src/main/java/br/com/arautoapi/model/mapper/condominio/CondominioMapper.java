package br.com.arautoapi.model.mapper.condominio;

import br.com.arautoapi.model.dto.autoria.AutoriaResponse;
import br.com.arautoapi.model.dto.condominio.CondominioResponse;
import br.com.arautoapi.model.dto.preparacao.PreparacaoRequest;
import br.com.arautoapi.model.entity.condominio.Condominio;
import br.com.arautoapi.model.entity.usuario.Usuario;
import br.com.arautoapi.model.mapper.autoria.AutoriaMapper;
import br.com.arautoapi.util.DataUtil;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {DataUtil.class, AutoriaMapper.class})
public interface CondominioMapper {

    @Mapping(target = "cadastro", source = "condominio")
    CondominioResponse toResponse(Condominio condominio);

    @Mapping(target = "em", source = "dataCriacao")
    @Mapping(target = "por", source = "cadastradoPor.nome")
    AutoriaResponse toCadastro(Condominio condominio);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "cadastradoPor", source = "sindico")
    @Mapping(target = "nome", source = "preparacaoRequest.condominio")
    Condominio toEntity(PreparacaoRequest preparacaoRequest, Usuario sindico);
}