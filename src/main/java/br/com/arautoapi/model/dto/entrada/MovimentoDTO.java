package br.com.arautoapi.model.dto.entrada;

import br.com.arautoapi.enums.SituacaoDaEntrada;
import br.com.arautoapi.enums.TipoPessoa;

import java.time.OffsetDateTime;
import java.util.UUID;

public record MovimentoDTO(

        OffsetDateTime em,

        String nome,

        TipoPessoa tipo,

        SituacaoDaEntrada situacao,

        UUID idUnidade

) {}