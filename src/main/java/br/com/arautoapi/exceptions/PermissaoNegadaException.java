package br.com.arautoapi.exceptions;

public class PermissaoNegadaException extends RuntimeException {

    public PermissaoNegadaException(String mensagem) {
        super(mensagem);
    }
}