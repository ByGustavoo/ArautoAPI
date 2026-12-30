package br.com.arautoapi.model.mapper.bloqueio;

import br.com.arautoapi.model.dto.bloqueio.BloqueioDetalhadoResponse;
import br.com.arautoapi.model.dto.bloqueio.BloqueioRequest;
import br.com.arautoapi.model.dto.bloqueio.BloqueioResponse;
import br.com.arautoapi.model.dto.bloqueio.DesbloqueioRequest;
import br.com.arautoapi.model.entity.autoria.Autoria;
import br.com.arautoapi.model.entity.bloqueio.Bloqueio;
import br.com.arautoapi.model.entity.usuario.Usuario;
import br.com.arautoapi.util.DataUtil;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.time.OffsetDateTime;

@Mapper(componentModel = "spring", uses = DataUtil.class)
public interface BloqueioMapper {

    @Mapping(target = "data", source = "dataCriacao")
    @Mapping(target = "bloqueadoEm", source = "dataCriacao")
    @Mapping(target = "bloqueadoPor", expression = "java(descreverQuemBloqueou(bloqueio))")
    BloqueioResponse toResponse(Bloqueio bloqueio);

    @Mapping(target = "ultimaTentativa", source = "ultimaTentativa")
    @Mapping(target = "data", source = "bloqueio.dataCriacao")
    @Mapping(target = "bloqueadoEm", source = "bloqueio.dataCriacao")
    @Mapping(target = "bloqueadoPor", expression = "java(descreverQuemBloqueou(bloqueio))")
    BloqueioDetalhadoResponse toDetalhadoResponse(Bloqueio bloqueio, OffsetDateTime ultimaTentativa);

    BloqueioResponse toResponse(BloqueioDetalhadoResponse bloqueioDetalhadoResponse);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "bloqueadoPor", source = "autor")
    @Mapping(target = "nome", source = "bloqueioRequest.nome")
    @Mapping(target = "cargoDeQuemBloqueou", source = "autor.cargo")
    @Mapping(target = "placa", source = "bloqueioRequest.placa")
    @Mapping(target = "motivo", source = "bloqueioRequest.motivo")
    Bloqueio toEntity(BloqueioRequest bloqueioRequest, Usuario autor);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "desbloqueio", source = "desbloqueio")
    @Mapping(target = "motivoDoDesbloqueio", source = "desbloqueioRequest.motivo")
    void desbloquear(DesbloqueioRequest desbloqueioRequest, Autoria desbloqueio, @MappingTarget Bloqueio bloqueio);

    default String descreverQuemBloqueou(Bloqueio bloqueio) {
        return bloqueio.getBloqueadoPor().getNome() + ", " + bloqueio.getCargoDeQuemBloqueou().toLowerCase();
    }
}