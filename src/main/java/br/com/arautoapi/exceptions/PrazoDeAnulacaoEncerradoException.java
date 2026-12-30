package br.com.arautoapi.exceptions;

public class PrazoDeAnulacaoEncerradoException extends RuntimeException {

    public PrazoDeAnulacaoEncerradoException(String mensagem) {
        super(mensagem);
    }
}