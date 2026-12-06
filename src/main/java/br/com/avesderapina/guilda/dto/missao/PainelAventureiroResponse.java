package br.com.avesderapina.guilda.dto.missao;

import br.com.avesderapina.guilda.domain.missao.StatusOferta;
import br.com.avesderapina.guilda.domain.missao.StatusSugestao;
import br.com.avesderapina.guilda.dto.grupo.ConviteGrupoResponse;
import br.com.avesderapina.guilda.dto.perfil.PerfilAventureiroResponse;

import java.time.Instant;
import java.util.List;

public record PainelAventureiroResponse(
        List<PerfilAventureiroResponse.GrupoResumoItem> grupos,
        List<MissaoResponse> missoesDosGrupos,
        List<ConviteGrupoResponse> convitesPendentes,
        List<SugestaoItem> sugestoesRecebidasComoChefe,
        List<OfertaItem> ofertasRecebidasComoChefe
) {
    public record SugestaoItem(
            Long id,
            Long missaoId,
            String missaoNome,
            Long grupoId,
            String grupoNome,
            Long aventureiroId,
            String aventureiroNome,
            String observacao,
            StatusSugestao status,
            Instant createdAt
    ) {}

    public record OfertaItem(
            Long id,
            Long missaoId,
            String missaoNome,
            Long grupoId,
            String grupoNome,
            Long solicitanteId,
            String solicitanteNome,
            StatusOferta status,
            Instant createdAt
    ) {}
}
