package br.com.arautoapi.exceptions;

public class AutorizacaoVencidaException extends RuntimeException {

    public AutorizacaoVencidaException(String mensagem) {
        super(mensagem);
    }
}