package br.com.avesderapina.guilda.dto.missao;

import java.time.Instant;
import java.util.List;

public record MissaoResponse(
        Long id,
        String nome,
        String objetivo,
        String local,
        List<String> recompensas,
        Long solicitanteId,
        String solicitanteNome,
        String solicitanteCidade,
        boolean foiRealizada,
        boolean realizadaComSucesso,
        String status,
        Long grupoQueConcluiuId,
        String grupoQueConcluiuNome,
        List<GrupoParticipanteItem> gruposQueAceitaram,
        Instant createdAt
) {
    public record GrupoParticipanteItem(
            Long id,
            String nome,
            boolean ehGrupoSolo
    ) {}
}
