package br.com.avesderapina.guilda.domain.missao;

import br.com.avesderapina.guilda.domain.grupo.GrupoAventureiros;
import br.com.avesderapina.guilda.domain.usuario.Solicitante;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "missoes")
public class Missao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String nome;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String objetivo;

    @Column(nullable = false, length = 140)
    private String local;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "solicitante_id", nullable = false)
    private Solicitante solicitante;

    @OneToMany(mappedBy = "missao", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<Recompensa> recompensas = new ArrayList<>();

    @ManyToMany
    @JoinTable(
            name = "missao_aceites",
            joinColumns = @JoinColumn(name = "missao_id"),
            inverseJoinColumns = @JoinColumn(name = "grupo_id")
    )
    private Set<GrupoAventureiros> gruposQueAceitaram = new HashSet<>();

    @Column(name = "foi_realizada", nullable = false)
    private boolean foiRealizada = false;

    @Column(name = "realizada_com_sucesso", nullable = false)
    private boolean realizadaComSucesso = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "grupo_concluiu_id")
    private GrupoAventureiros grupoQueConcluiu;

    @Column(nullable = false)
    private boolean ativa = true;

    @Version
    @Column(nullable = false)
    private long version = 0L;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public void definirRecompensas(List<String> descricoes) {
        this.recompensas.clear();
        if (descricoes == null) {
            return;
        }
        for (String desc : descricoes) {
            if (desc != null && !desc.isBlank()) {
                Recompensa r = new Recompensa();
                r.setDescricao(desc.trim());
                r.setMissao(this);
                this.recompensas.add(r);
            }
        }
    }

    public String getStatusLabel() {
        if (foiRealizada) {
            return realizadaComSucesso ? "Concluída com sucesso" : "Realizada sem sucesso";
        }
        return gruposQueAceitaram.isEmpty() ? "Ativa" : "Em andamento";
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getObjetivo() { return objetivo; }
    public void setObjetivo(String objetivo) { this.objetivo = objetivo; }
    public String getLocal() { return local; }
    public void setLocal(String local) { this.local = local; }
    public Solicitante getSolicitante() { return solicitante; }
    public void setSolicitante(Solicitante solicitante) { this.solicitante = solicitante; }
    public List<Recompensa> getRecompensas() { return recompensas; }
    public Set<GrupoAventureiros> getGruposQueAceitaram() { return gruposQueAceitaram; }
    public boolean isFoiRealizada() { return foiRealizada; }
    public void setFoiRealizada(boolean foiRealizada) { this.foiRealizada = foiRealizada; }
    public boolean isRealizadaComSucesso() { return realizadaComSucesso; }
    public void setRealizadaComSucesso(boolean realizadaComSucesso) { this.realizadaComSucesso = realizadaComSucesso; }
    public GrupoAventureiros getGrupoQueConcluiu() { return grupoQueConcluiu; }
    public void setGrupoQueConcluiu(GrupoAventureiros grupoQueConcluiu) { this.grupoQueConcluiu = grupoQueConcluiu; }
    public boolean isAtiva() { return ativa; }
    public void setAtiva(boolean ativa) { this.ativa = ativa; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Missao other)) return false;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
