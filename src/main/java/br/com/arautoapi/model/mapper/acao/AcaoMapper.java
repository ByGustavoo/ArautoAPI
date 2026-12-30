package br.com.arautoapi.model.mapper.acao;

import br.com.arautoapi.model.dto.acao.AcaoDTO;
import br.com.arautoapi.model.dto.acao.AcaoResponse;
import br.com.arautoapi.model.entity.acao.Acao;
import br.com.arautoapi.model.entity.usuario.Usuario;
import br.com.arautoapi.util.DataUtil;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = DataUtil.class)
public interface AcaoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "usuario", source = "usuario")
    @Mapping(target = "dataCriacao", ignore = true)
    Acao toEntity(AcaoDTO acaoDTO, Usuario usuario);

    @Mapping(target = "em", source = "dataCriacao")
    @Mapping(target = "por", source = "usuario.nome")
    @Mapping(target = "importacao", ignore = true)
    AcaoResponse toResponse(Acao acao);
}