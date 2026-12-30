package br.com.arautoapi.model.mapper.entrada;

import br.com.arautoapi.enums.SituacaoDaEntrada;
import br.com.arautoapi.model.dto.consulta.VisitaResponse;
import br.com.arautoapi.model.dto.entrada.AutorizacaoUsadaResponse;
import br.com.arautoapi.model.dto.entrada.EntradaNegadaRequest;
import br.com.arautoapi.model.dto.entrada.EntradaRequest;
import br.com.arautoapi.model.dto.entrada.EntradaResponse;
import br.com.arautoapi.model.dto.entrada.RegistroDeEntradaResponse;
import br.com.arautoapi.model.entity.autoria.Autoria;
import br.com.arautoapi.model.entity.autorizacao.Autorizacao;
import br.com.arautoapi.model.entity.entrada.Entrada;
import br.com.arautoapi.model.entity.unidade.Unidade;
import br.com.arautoapi.model.entity.usuario.Usuario;
import br.com.arautoapi.model.mapper.autoria.AutoriaMapper;
import br.com.arautoapi.model.mapper.autorizacao.ValidadeMapper;
import br.com.arautoapi.model.mapper.unidade.EnderecoUnidadeMapper;
import br.com.arautoapi.util.DataUtil;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = {DataUtil.class, AutoriaMapper.class, ValidadeMapper.class, EnderecoUnidadeMapper.class}, imports = SituacaoDaEntrada.class)
public interface EntradaMapper {

    @Mapping(target = "dataHora", source = "dataCriacao")
    @Mapping(target = "porteiro", source = "porteiro.nome")
    @Mapping(target = "unidade", source = "unidade.endereco")
    @Mapping(target = "autorizacao", source = "entrada", conditionExpression = "java(entrada.getAutorizacao() != null)")
    RegistroDeEntradaResponse toRegistroResponse(Entrada entrada);

    @Mapping(target = "id", source = "autorizacao.id")
    @Mapping(target = "validade", source = "validadeUsada")
    AutorizacaoUsadaResponse toAutorizacaoUsadaResponse(Entrada entrada);

    @Mapping(target = "dataHora", source = "dataCriacao")
    @Mapping(target = "unidade", source = "unidade.endereco")
    EntradaResponse toResponse(Entrada entrada);

    @Mapping(target = "morador", source = "liberadoPor")
    @Mapping(target = "dataHora", source = "dataCriacao")
    @Mapping(target = "porteiro", source = "porteiro.nome")
    @Mapping(target = "unidade", source = "unidade.endereco")
    @Mapping(target = "negada", expression = "java(entrada.getSituacao() == SituacaoDaEntrada.NEGADA)")
    VisitaResponse toVisitaResponse(Entrada entrada);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "unidade", source = "unidade")
    @Mapping(target = "porteiro", source = "porteiro")
    @Mapping(target = "autorizacao", source = "autorizacao")
    @Mapping(target = "situacao", constant = "REGISTRADA")
    @Mapping(target = "nome", source = "entradaRequest.nome")
    @Mapping(target = "tipo", source = "entradaRequest.tipo")
    @Mapping(target = "placa", source = "entradaRequest.placa")
    @Mapping(target = "empresa", source = "entradaRequest.empresa")
    @Mapping(target = "validadeUsada", source = "autorizacao.validade")
    @Mapping(target = "liberadoPor", source = "entradaRequest.liberadoPor")
    Entrada toEntity(EntradaRequest entradaRequest, Unidade unidade, Autorizacao autorizacao, Usuario porteiro);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "unidade", source = "unidade")
    @Mapping(target = "situacao", constant = "NEGADA")
    @Mapping(target = "porteiro", source = "porteiro")
    @Mapping(target = "nome", source = "entradaNegadaRequest.nome")
    @Mapping(target = "tipo", source = "entradaNegadaRequest.tipo")
    @Mapping(target = "placa", source = "entradaNegadaRequest.placa")
    @Mapping(target = "motivo", source = "entradaNegadaRequest.motivo")
    @Mapping(target = "empresa", source = "entradaNegadaRequest.empresa")
    Entrada toEntity(EntradaNegadaRequest entradaNegadaRequest, Unidade unidade, Usuario porteiro);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "situacao", constant = "ANULADA")
    @Mapping(target = "anulacao", source = "anulacao")
    void anular(Autoria anulacao, @MappingTarget Entrada entrada);
}