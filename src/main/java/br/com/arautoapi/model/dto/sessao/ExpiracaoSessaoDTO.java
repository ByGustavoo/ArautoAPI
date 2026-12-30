package br.com.arautoapi.model.dto.sessao;

import br.com.arautoapi.enums.PerfilUsuario;

import java.time.OffsetDateTime;

public record ExpiracaoSessaoDTO(

        PerfilUsuario porteiro,

        OffsetDateTime abertaAte,

        OffsetDateTime usadaAte

) {}