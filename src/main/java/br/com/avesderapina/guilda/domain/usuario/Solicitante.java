package br.com.avesderapina.guilda.domain.usuario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "solicitantes")
@PrimaryKeyJoinColumn(name = "usuario_id")
public class Solicitante extends Usuario {

    @Column(nullable = false, length = 120)
    private String cidade;

    public Solicitante() {
        setTipo(TipoUsuario.SOLICITANTE);
    }

    public String getCidade() { return cidade; }
    public void setCidade(String cidade) { this.cidade = cidade; }
}
