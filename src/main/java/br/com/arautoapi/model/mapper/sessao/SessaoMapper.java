package br.com.arautoapi.model.mapper.sessao;

import br.com.arautoapi.model.entity.sessao.Sessao;
import br.com.arautoapi.model.entity.usuario.Usuario;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.OffsetDateTime;

@Mapper(componentModel = "spring")
public interface SessaoMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "token", source = "token")
    @Mapping(target = "usuario", source = "usuario")
    @Mapping(target = "ultimoUso", source = "agora")
    @Mapping(target = "dataCriacao", source = "agora")
    Sessao toEntity(Usuario usuario, String token, OffsetDateTime agora);
}