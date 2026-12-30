package br.com.arautoapi.model.dto.acao;

import br.com.arautoapi.enums.TipoAcao;

public record AcaoDTO(

        TipoAcao tipo,

        String descricao,

        String alvo

) {}