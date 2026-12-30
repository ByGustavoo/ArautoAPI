package br.com.arautoapi.exceptions;

import lombok.Getter;

import java.time.Duration;

@Getter
public class MuitasTentativasException extends RuntimeException {

    private final Duration espera;

    public MuitasTentativasException(String mensagem, Duration espera) {
        super(mensagem);
        this.espera = espera;
    }
}