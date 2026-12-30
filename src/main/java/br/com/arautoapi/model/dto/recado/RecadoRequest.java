package br.com.arautoapi.model.dto.recado;

import br.com.arautoapi.enums.CategoriaRecado;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Representa os dados de um recado.")
public record RecadoRequest(

        String texto,

        CategoriaRecado categoria

) {}