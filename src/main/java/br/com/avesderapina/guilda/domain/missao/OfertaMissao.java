package br.com.avesderapina.guilda.domain.missao;

import br.com.avesderapina.guilda.domain.grupo.GrupoAventureiros;
import br.com.avesderapina.guilda.domain.usuario.Solicitante;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "ofertas_missao")
public class OfertaMissao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "missao_id", nullable = false)
    private Missao missao;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "grupo_id", nullable = false)
    private GrupoAventureiros grupo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "solicitante_id", nullable = false)
    private Solicitante solicitante;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusOferta status = StatusOferta.PENDENTE;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "respondido_em")
    private Instant respondidoEm;

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public Missao getMissao() { return missao; }
    public void setMissao(Missao missao) { this.missao = missao; }
    public GrupoAventureiros getGrupo() { return grupo; }
    public void setGrupo(GrupoAventureiros grupo) { this.grupo = grupo; }
    public Solicitante getSolicitante() { return solicitante; }
    public void setSolicitante(Solicitante solicitante) { this.solicitante = solicitante; }
    public StatusOferta getStatus() { return status; }
    public void setStatus(StatusOferta status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getRespondidoEm() { return respondidoEm; }
    public void setRespondidoEm(Instant respondidoEm) { this.respondidoEm = respondidoEm; }
}
