package br.com.avesderapina.guilda.domain.grupo;

import br.com.avesderapina.guilda.domain.missao.Missao;
import br.com.avesderapina.guilda.domain.usuario.Aventureiro;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "grupos")
public class GrupoAventureiros {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    @Column(name = "foto_perfil_path", length = 500)
    private String fotoPerfilPath;

    @Column(name = "eh_grupo_solo", nullable = false)
    private boolean ehGrupoSolo = false;

    @Column(nullable = false)
    private boolean ativo = true;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "chefe_id", nullable = false)
    private Aventureiro chefe;

    @ManyToMany
    @JoinTable(
            name = "grupo_membros",
            joinColumns = @JoinColumn(name = "grupo_id"),
            inverseJoinColumns = @JoinColumn(name = "aventureiro_id")
    )
    private Set<Aventureiro> membros = new HashSet<>();

    @ManyToMany(mappedBy = "gruposQueAceitaram")
    private Set<Missao> missoesAceitasLista = new HashSet<>();

    @Column(name = "missoes_aceitas", nullable = false)
    private int missoesAceitas = 0;

    @Column(name = "missoes_bem_sucedidas", nullable = false)
    private int missoesBemSucedidas = 0;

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

    public void adicionarMembro(Aventureiro aventureiro) {
        this.membros.add(aventureiro);
        aventureiro.getGrupos().add(this);
    }

    public void removerMembro(Aventureiro aventureiro) {
        this.membros.remove(aventureiro);
        aventureiro.getGrupos().remove(this);
    }

    public void incrementarMissoesAceitas() {
        this.missoesAceitas++;
    }

    public void incrementarMissoesBemSucedidas() {
        this.missoesBemSucedidas++;
    }

    public double calcularTaxaSucesso() {
        return missoesAceitas == 0 ? 0.0 : (double) missoesBemSucedidas / missoesAceitas;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public String getFotoPerfilPath() { return fotoPerfilPath; }
    public void setFotoPerfilPath(String fotoPerfilPath) { this.fotoPerfilPath = fotoPerfilPath; }
    public boolean isEhGrupoSolo() { return ehGrupoSolo; }
    public void setEhGrupoSolo(boolean ehGrupoSolo) { this.ehGrupoSolo = ehGrupoSolo; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
    public Aventureiro getChefe() { return chefe; }
    public void setChefe(Aventureiro chefe) { this.chefe = chefe; }
    public Set<Aventureiro> getMembros() { return membros; }
    public Set<Missao> getMissoesAceitasLista() { return missoesAceitasLista; }
    public int getMissoesAceitas() { return missoesAceitas; }
    public void setMissoesAceitas(int missoesAceitas) { this.missoesAceitas = missoesAceitas; }
    public int getMissoesBemSucedidas() { return missoesBemSucedidas; }
    public void setMissoesBemSucedidas(int missoesBemSucedidas) { this.missoesBemSucedidas = missoesBemSucedidas; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof GrupoAventureiros other)) return false;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
