package br.com.arautoapi.model.mapper.acao;

import br.com.arautoapi.model.dto.acao.AcaoDTO;
import br.com.arautoapi.model.entity.acao.Acao;
import br.com.arautoapi.model.entity.usuario.Usuario;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AcaoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "usuario", source = "usuario")
    @Mapping(target = "dataCriacao", ignore = true)
    Acao toEntity(AcaoDTO acaoDTO, Usuario usuario);
}