package br.com.arautoapi.exceptions;

public class UsuarioDesativadoException extends RuntimeException {

    public UsuarioDesativadoException(String mensagem) {
        super(mensagem);
    }
}