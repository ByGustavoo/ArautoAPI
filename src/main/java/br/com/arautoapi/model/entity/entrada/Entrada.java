package br.com.arautoapi.model.entity.entrada;

import br.com.arautoapi.enums.SituacaoDaEntrada;
import br.com.arautoapi.enums.TipoPessoa;
import br.com.arautoapi.model.entity.autoria.Autoria;
import br.com.arautoapi.model.entity.autorizacao.Autorizacao;
import br.com.arautoapi.model.entity.autorizacao.Validade;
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
@Table(name = "entradas", schema = "arauto")
public class Entrada {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 80)
    private String nome;

    @Column(name = "nome_busca", insertable = false, updatable = false)
    private String nomeBusca;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoPessoa tipo;

    @Column(length = 80)
    private String empresa;

    @Column(length = 8)
    private String placa;

    @Column(name = "placa_busca", insertable = false, updatable = false)
    private String placaBusca;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_unidade")
    private Unidade unidade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private SituacaoDaEntrada situacao;

    @Column(name = "liberado_por", length = 80)
    private String liberadoPor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_autorizacao")
    private Autorizacao autorizacao;

    @Embedded
    private Validade validadeUsada;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_porteiro", nullable = false)
    private Usuario porteiro;

    @Column(length = 200)
    private String motivo;

    @Embedded
    @AttributeOverride(name = "em", column = @Column(name = "anulada_em"))
    @AssociationOverride(name = "por", joinColumns = @JoinColumn(name = "id_anulada_por"))
    private Autoria anulacao;

    @CreationTimestamp
    @Column(name = "data_criacao", nullable = false, updatable = false)
    private OffsetDateTime dataCriacao;

    @UpdateTimestamp
    @Column(name = "data_atualizacao", nullable = false)
    private OffsetDateTime dataAtualizacao;
}