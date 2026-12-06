package br.com.avesderapina.guilda.dto.notificacao;

import br.com.avesderapina.guilda.domain.notificacao.TipoNotificacao;
import java.time.Instant;
import java.util.List;

public record NotificacaoResponse(
        Long id,
        TipoNotificacao tipo,
        String mensagem,
        String linkReferencia,
        boolean lida,
        Instant createdAt
) {
    public record NotificacoesPageResponse(
            long naoLidas,
            int page,
            int size,
            long totalElements,
            int totalPages,
            List<NotificacaoResponse> content
    ) {}
}
