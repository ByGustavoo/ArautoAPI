package br.com.arautoapi.exceptions;

import br.com.arautoapi.model.dto.bloqueio.BloqueioResponse;
import lombok.Getter;

@Getter
public class EntradaBloqueadaException extends RuntimeException {

    private final transient BloqueioResponse bloqueio;

    public EntradaBloqueadaException(String mensagem, BloqueioResponse bloqueio) {
        super(mensagem);
        this.bloqueio = bloqueio;
    }
}