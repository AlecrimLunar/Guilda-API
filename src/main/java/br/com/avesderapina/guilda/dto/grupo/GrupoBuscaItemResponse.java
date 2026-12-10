package br.com.avesderapina.guilda.dto.grupo;

public record GrupoBuscaItemResponse(
        Long id,
        String nome,
        String descricao,
        String fotoUrl,
        boolean ehGrupoSolo,
        Long chefeId,
        String chefeNome,
        int quantidadeMembros,
        int missoesAceitas,
        int missoesBemSucedidas
) {}
