package br.com.arautoapi.model.entity.encomenda;

import br.com.arautoapi.model.entity.unidade.Unidade;
import br.com.arautoapi.model.entity.usuario.Usuario;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "encomendas", schema = "arauto")
public class Encomenda {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_unidade", nullable = false)
    private Unidade unidade;

    @Column(nullable = false, length = 80)
    private String destinatario;

    @Column(nullable = false)
    private short volumes;

    @Column(length = 60)
    private String descricao;

    @Column(length = 80)
    private String transportadora;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_recebida_por", nullable = false)
    private Usuario recebidaPor;

    @Column(name = "retirada_por", length = 80)
    private String retiradaPor;

    @Column(name = "retirada_em")
    private OffsetDateTime retiradaEm;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_entregue_por")
    private Usuario entreguePor;

    @CreationTimestamp
    @Column(name = "data_criacao", nullable = false, updatable = false)
    private OffsetDateTime dataCriacao;

    @UpdateTimestamp
    @Column(name = "data_atualizacao", nullable = false)
    private OffsetDateTime dataAtualizacao;
}