package br.com.avesderapina.guilda.domain.usuario;

import br.com.avesderapina.guilda.domain.grupo.GrupoAventureiros;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "aventureiros")
@PrimaryKeyJoinColumn(name = "usuario_id")
public class Aventureiro extends Usuario {

    @Column(nullable = false, length = 60)
    private String classe;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    @Column(name = "missoes_aceitas", nullable = false)
    private int missoesAceitas = 0;

    @Column(name = "missoes_bem_sucedidas", nullable = false)
    private int missoesBemSucedidas = 0;

    @ManyToMany(mappedBy = "membros")
    private Set<GrupoAventureiros> grupos = new HashSet<>();

    public Aventureiro() {
        setTipo(TipoUsuario.AVENTUREIRO);
    }

    public void incrementarMissoesAceitas() {
        this.missoesAceitas++;
    }

    public void incrementarMissoesBemSucedidas() {
        this.missoesBemSucedidas++;
    }

    public String getClasse() { return classe; }
    public void setClasse(String classe) { this.classe = classe; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public int getMissoesAceitas() { return missoesAceitas; }
    public void setMissoesAceitas(int missoesAceitas) { this.missoesAceitas = missoesAceitas; }
    public int getMissoesBemSucedidas() { return missoesBemSucedidas; }
    public void setMissoesBemSucedidas(int missoesBemSucedidas) { this.missoesBemSucedidas = missoesBemSucedidas; }
    public Set<GrupoAventureiros> getGrupos() { return grupos; }
}
