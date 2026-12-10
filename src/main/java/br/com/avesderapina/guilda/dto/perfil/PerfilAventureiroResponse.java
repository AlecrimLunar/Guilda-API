package br.com.avesderapina.guilda.dto.perfil;

import java.util.List;

public record PerfilAventureiroResponse(
        Long id,
        String nome,
        String classe,
        String email,
        String descricao,
        String fotoUrl,
        int missoesAceitas,
        int missoesBemSucedidas,
        List<GrupoResumoItem> grupos
) {
    public record GrupoResumoItem(
            Long id,
            String nome,
            String fotoUrl,
            boolean ehGrupoSolo,
            boolean ehChefe
    ) {}
}
