package br.com.arautoapi.model.mapper.entrada;

import br.com.arautoapi.model.dto.entrada.AutorizacaoUsadaResponse;
import br.com.arautoapi.model.dto.entrada.RegistroDeEntradaResponse;
import br.com.arautoapi.model.entity.entrada.Entrada;
import br.com.arautoapi.model.mapper.autoria.AutoriaMapper;
import br.com.arautoapi.model.mapper.autorizacao.ValidadeMapper;
import br.com.arautoapi.model.mapper.unidade.EnderecoUnidadeMapper;
import br.com.arautoapi.util.DataUtil;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {DataUtil.class, AutoriaMapper.class, ValidadeMapper.class, EnderecoUnidadeMapper.class})
public interface EntradaMapper {

    @Mapping(target = "dataHora", source = "dataCriacao")
    @Mapping(target = "porteiro", source = "porteiro.nome")
    @Mapping(target = "unidade", source = "unidade.endereco")
    @Mapping(target = "autorizacao", source = "entrada", conditionExpression = "java(entrada.getAutorizacao() != null)")
    RegistroDeEntradaResponse toRegistroResponse(Entrada entrada);

    @Mapping(target = "id", source = "autorizacao.id")
    @Mapping(target = "validade", source = "validadeUsada")
    AutorizacaoUsadaResponse toAutorizacaoUsadaResponse(Entrada entrada);
}