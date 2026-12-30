package br.com.arautoapi.model.dto.unidade;

import java.util.UUID;

public record TotalDaUnidadeDTO(

        UUID idUnidade,

        long total

) {}