package br.com.avesderapina.guilda.domain.grupo;

import br.com.avesderapina.guilda.domain.usuario.Aventureiro;
import jakarta.persistence.*;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "convites_grupo")
public class ConviteGrupo {

    public static final int PRAZO_DIAS = 7;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "grupo_id", nullable = false)
    private GrupoAventureiros grupo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aventureiro_convidado_id", nullable = false)
    private Aventureiro aventureiroConvidado;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusConvite status = StatusConvite.PENDENTE;

    @Column(name = "enviado_em", nullable = false, updatable = false)
    private Instant enviadoEm;

    @Column(name = "expira_em", nullable = false)
    private Instant expiraEm;

    @Column(name = "respondido_em")
    private Instant respondidoEm;

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        if (this.enviadoEm == null) {
            this.enviadoEm = now;
        }
        if (this.expiraEm == null) {
            this.expiraEm = this.enviadoEm.plus(PRAZO_DIAS, ChronoUnit.DAYS);
        }
    }

    public boolean isExpirado(Instant agora) {
        return !expiraEm.isAfter(agora);
    }

    public Long getId() { return id; }
    public GrupoAventureiros getGrupo() { return grupo; }
    public void setGrupo(GrupoAventureiros grupo) { this.grupo = grupo; }
    public Aventureiro getAventureiroConvidado() { return aventureiroConvidado; }
    public void setAventureiroConvidado(Aventureiro aventureiroConvidado) { this.aventureiroConvidado = aventureiroConvidado; }
    public StatusConvite getStatus() { return status; }
    public void setStatus(StatusConvite status) { this.status = status; }
    public Instant getEnviadoEm() { return enviadoEm; }
    public Instant getExpiraEm() { return expiraEm; }
    public void setExpiraEm(Instant expiraEm) { this.expiraEm = expiraEm; }
    public Instant getRespondidoEm() { return respondidoEm; }
    public void setRespondidoEm(Instant respondidoEm) { this.respondidoEm = respondidoEm; }
}
