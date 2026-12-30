package br.com.arautoapi.model.dto.autorizacao;

import br.com.arautoapi.enums.TipoValidade;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.List;

@Schema(description = "Representa quando a autorização vale. Só vão os campos do tipo.")
public record ValidadeRequest(

        TipoValidade tipo,

        LocalDate dia,

        LocalDate inicio,

        LocalDate fim,

        @Schema(description = "Dias da semana, de 0, domingo, a 6, sábado")
        List<Integer> dias

) {}