package br.com.arautoapi.model.dto.sessao;

import br.com.arautoapi.model.dto.usuario.UsuarioDTO;

public record SessaoAbertaDTO(

        String token,

        UsuarioDTO usuario

) {}