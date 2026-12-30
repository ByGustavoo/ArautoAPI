package br.com.arautoapi.model.entity.sessao;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@Table(name = "tentativas_login", schema = "arauto")
public class TentativaLogin {

    @Id
    private String usuario;

    @Column(nullable = false)
    private short erros;

    @Column(name = "bloqueado_ate")
    private OffsetDateTime bloqueadoAte;

    @UpdateTimestamp
    @Column(name = "data_atualizacao", nullable = false)
    private OffsetDateTime dataAtualizacao;
}