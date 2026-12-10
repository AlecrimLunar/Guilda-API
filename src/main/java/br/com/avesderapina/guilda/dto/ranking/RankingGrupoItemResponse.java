package br.com.avesderapina.guilda.dto.ranking;

public record RankingGrupoItemResponse(
        int posicao,
        Long grupoId,
        String nome,
        String fotoUrl,
        boolean ehGrupoSolo,
        Long chefeId,
        String chefeNome,
        int quantidadeMembros,
        int missoesAceitas,
        int missoesBemSucedidas,
        double taxaSucessoPercentual
) {}
