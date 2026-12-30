package br.com.arautoapi.exceptions;

public class PorteiroInvalidoException extends RuntimeException {

    public PorteiroInvalidoException(String mensagem) {
        super(mensagem);
    }
}