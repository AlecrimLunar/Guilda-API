package br.com.avesderapina.guilda.dto.missao;

import br.com.avesderapina.guilda.domain.missao.StatusSugestao;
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
        String solicitanteFotoUrl,
        boolean foiRealizada,
        boolean realizadaComSucesso,
        String status,
        Long grupoQueConcluiuId,
        String grupoQueConcluiuNome,
        List<GrupoParticipanteItem> gruposQueAceitaram,
        List<SugestaoRecebidaItem> sugestoesRecebidas,
        Instant createdAt
) {
    public record GrupoParticipanteItem(
            Long id,
            String nome,
            String fotoUrl,
            boolean ehGrupoSolo
    ) {}

    public record SugestaoRecebidaItem(
            Long id,
            Long grupoId,
            String grupoNome,
            Long aventureiroId,
            String aventureiroNome,
            String aventureiroFotoUrl,
            String observacao,
            StatusSugestao status,
            Instant createdAt
    ) {}
}
