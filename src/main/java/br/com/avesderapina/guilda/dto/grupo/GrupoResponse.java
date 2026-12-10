package br.com.avesderapina.guilda.dto.grupo;

import java.util.List;

public record GrupoResponse(
        Long id,
        String nome,
        String descricao,
        String fotoUrl,
        boolean ehGrupoSolo,
        Long chefeId,
        String chefeNome,
        int missoesAceitas,
        int missoesBemSucedidas,
        List<MembroGrupoItem> membros,
        List<MissaoGrupoItem> missoes
) {
    public record MembroGrupoItem(
            Long id,
            String nome,
            String classe,
            String fotoUrl,
            boolean ehChefe
    ) {}

    public record MissaoGrupoItem(
            Long id,
            String nome,
            String local,
            String status,
            boolean vencidaPeloGrupo
    ) {}
}
