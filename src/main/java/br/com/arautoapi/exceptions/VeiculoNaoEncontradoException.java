package br.com.arautoapi.exceptions;

public class VeiculoNaoEncontradoException extends RuntimeException {

    public VeiculoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}