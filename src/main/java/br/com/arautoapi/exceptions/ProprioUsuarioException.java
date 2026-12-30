package br.com.arautoapi.exceptions;

public class ProprioUsuarioException extends RuntimeException {

    public ProprioUsuarioException(String mensagem) {
        super(mensagem);
    }
}