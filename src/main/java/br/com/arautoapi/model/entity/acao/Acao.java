package br.com.arautoapi.model.entity.acao;

import br.com.arautoapi.enums.TipoAcao;
import br.com.arautoapi.model.entity.unidade.EnderecoUnidade;
import br.com.arautoapi.model.entity.usuario.Usuario;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "acoes", schema = "arauto")
public class Acao {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private TipoAcao tipo;

    @Column(nullable = false)
    private String descricao;

    private String alvo;

    @Embedded
    private EnderecoUnidade unidade;

    @Column(nullable = false)
    private List<String> pessoas;

    @Column(nullable = false)
    private List<String> placas;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @CreationTimestamp
    @Column(name = "data_criacao", nullable = false, updatable = false)
    private OffsetDateTime dataCriacao;
}