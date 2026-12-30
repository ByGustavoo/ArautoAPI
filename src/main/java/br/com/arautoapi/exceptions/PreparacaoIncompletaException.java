package br.com.arautoapi.exceptions;

public class PreparacaoIncompletaException extends RuntimeException {

    public PreparacaoIncompletaException(String mensagem) {
        super(mensagem);
    }
}