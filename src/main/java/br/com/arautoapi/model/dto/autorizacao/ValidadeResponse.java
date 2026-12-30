package br.com.arautoapi.model.dto.autorizacao;

import br.com.arautoapi.enums.TipoValidade;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Representa quando a autorização vale. Só aparecem os campos do tipo.")
public record ValidadeResponse(

        TipoValidade tipo,

        LocalDate dia,

        LocalDate inicio,

        LocalDate fim,

        @Schema(description = "Dias da semana, de 0, domingo, a 6, sábado")
        List<Integer> dias

) {}