package br.com.arautoapi.model.dto.acao;

import br.com.arautoapi.enums.TipoAcao;
import br.com.arautoapi.model.dto.unidade.EnderecoUnidadeResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Schema(description = "Representa uma ação feita no sistema.")
public record AcaoResponse(

        UUID id,

        LocalDateTime em,

        @Schema(description = "Nome atual de quem fez")
        String por,

        TipoAcao tipo,

        String descricao,

        String alvo,

        EnderecoUnidadeResponse unidade,

        @Schema(description = "Só para a busca encontrar a ação")
        List<String> pessoas,

        @Schema(description = "Só para a busca encontrar a ação")
        List<String> placas,

        @Schema(description = "Nula enquanto a importação de planilha não existe")
        ImportacaoResponse importacao

) {}