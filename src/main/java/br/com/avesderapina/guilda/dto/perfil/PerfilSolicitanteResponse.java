package br.com.avesderapina.guilda.dto.perfil;

import java.util.List;

public record PerfilSolicitanteResponse(
        Long id,
        String nome,
        String cidade,
        String email,
        String fotoUrl,
        long missoesPostadas,
        List<MissaoCardResumo> missoes
) {
    public record MissaoCardResumo(
            Long id,
            String nome,
            String local,
            List<String> recompensas,
            String status
    ) {}
}
