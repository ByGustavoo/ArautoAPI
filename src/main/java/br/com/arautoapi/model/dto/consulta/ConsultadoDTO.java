package br.com.arautoapi.model.dto.consulta;

import java.util.List;

public sealed interface ConsultadoDTO permits VisitanteDTO, MoradorConsultadoDTO {

    String nome();

    boolean temNome();

    List<String> placas();
}