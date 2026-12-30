package br.com.arautoapi.model.dto.unidade;

import java.util.UUID;

public record RemocaoDeMoradorDTO(

        String chave,

        UUID idMorador,

        UUID idNovoTitular

) {}