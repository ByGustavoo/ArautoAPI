package br.com.arautoapi.model.dto.sessao;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Representa a pessoa que tocou no próprio nome para entrar.")
public record SessaoRequest(

        UUID idUsuario

) {}