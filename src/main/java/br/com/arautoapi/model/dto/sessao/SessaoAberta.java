package br.com.arautoapi.model.dto.sessao;

import br.com.arautoapi.model.dto.usuario.UsuarioResponseDTO;

public record SessaoAberta(

        String token,

        UsuarioResponseDTO usuario

) {}