package br.com.arautoapi.model.mapper.pessoa;

import br.com.arautoapi.model.dto.autorizacao.AutorizacaoResponse;
import br.com.arautoapi.model.dto.bloqueio.BloqueioDetalhadoResponse;
import br.com.arautoapi.model.dto.consulta.VisitanteDTO;
import br.com.arautoapi.model.entity.entrada.Entrada;
import br.com.arautoapi.model.entity.pessoa.Pessoa;
import br.com.arautoapi.model.mapper.unidade.EnderecoUnidadeMapper;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", uses = EnderecoUnidadeMapper.class)
public interface PessoaMapper {

    @Mapping(target = "unidade", source = "unidade.endereco")
    VisitanteDTO toVisitanteDTO(Pessoa pessoa);

    @Mapping(target = "empresa", ignore = true)
    @Mapping(target = "documento", ignore = true)
    @Mapping(target = "tipo", constant = "VISITANTE")
    VisitanteDTO toVisitanteDTO(AutorizacaoResponse autorizacaoResponse);

    @Mapping(target = "empresa", ignore = true)
    @Mapping(target = "unidade", ignore = true)
    @Mapping(target = "documento", ignore = true)
    @Mapping(target = "tipo", constant = "VISITANTE")
    @Mapping(target = "nome", source = "nome", defaultValue = VisitanteDTO.SEM_NOME)
    VisitanteDTO toVisitanteDTO(BloqueioDetalhadoResponse bloqueioDetalhadoResponse);

    @Mapping(target = "placa", source = "placa")
    VisitanteDTO toVisitanteDTO(VisitanteDTO visitanteDTO, String placa);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "nome", source = "entrada.nome")
    @Mapping(target = "tipo", source = "entrada.tipo")
    @Mapping(target = "documento", source = "documento")
    @Mapping(target = "placa", source = "entrada.placa")
    @Mapping(target = "empresa", source = "entrada.empresa")
    @Mapping(target = "unidade", source = "entrada.unidade")
    Pessoa toEntity(Entrada entrada, String documento);

    @BeanMapping(ignoreByDefault = true, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "placa", source = "entrada.placa", conditionExpression = "java(pessoa.getPlaca() == null)")
    @Mapping(target = "documento", source = "documento", conditionExpression = "java(pessoa.getDocumento() == null)")
    @Mapping(target = "empresa", source = "entrada.empresa", conditionExpression = "java(pessoa.getEmpresa() == null)")
    void completar(Entrada entrada, String documento, @MappingTarget Pessoa pessoa);
}