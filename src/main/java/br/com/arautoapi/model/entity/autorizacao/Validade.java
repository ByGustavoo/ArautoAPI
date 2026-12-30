package br.com.arautoapi.model.entity.autorizacao;

import br.com.arautoapi.enums.TipoValidade;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Getter
@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Validade {

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_validade", length = 14)
    private TipoValidade tipo;

    private LocalDate dia;

    private LocalDate inicio;

    private LocalDate fim;

    @Column(name = "dias_da_semana")
    private List<Integer> dias;
}