package br.com.arautoapi.model.entity.unidade;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class EnderecoUnidade {

    @Column(length = 3)
    private String bloco;

    @Column(length = 4)
    private String apartamento;

    @Column(length = 4)
    private String casa;
}