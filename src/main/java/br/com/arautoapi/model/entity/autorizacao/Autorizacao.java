package br.com.arautoapi.model.entity.autorizacao;

import br.com.arautoapi.model.entity.autoria.Autoria;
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
@Table(name = "autorizacoes", schema = "arauto")
public class Autorizacao {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 80)
    private String nome;

    @Column(name = "nome_busca", insertable = false, updatable = false)
    private String nomeBusca;

    @Column(length = 8)
    private String placa;

    @Column(name = "placa_busca", insertable = false, updatable = false)
    private String placaBusca;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_unidade", nullable = false)
    private Unidade unidade;

    @Embedded
    private Validade validade;

    @Column(name = "quem_pediu", nullable = false, length = 80)
    private String quemPediu;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_registrada_por", nullable = false)
    private Usuario registradaPor;

    @Embedded
    @AttributeOverride(name = "em", column = @Column(name = "alterada_em"))
    @AssociationOverride(name = "por", joinColumns = @JoinColumn(name = "id_alterada_por"))
    private Autoria alteracao;

    @Embedded
    @AttributeOverride(name = "em", column = @Column(name = "cancelada_em"))
    @AssociationOverride(name = "por", joinColumns = @JoinColumn(name = "id_cancelada_por"))
    private Autoria cancelamento;

    @CreationTimestamp
    @Column(name = "data_criacao", nullable = false, updatable = false)
    private OffsetDateTime dataCriacao;

    @UpdateTimestamp
    @Column(name = "data_atualizacao", nullable = false)
    private OffsetDateTime dataAtualizacao;
}