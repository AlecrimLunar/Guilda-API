package br.com.avesderapina.guilda.dto.grupo;

import br.com.avesderapina.guilda.domain.grupo.StatusConvite;
import java.time.Instant;

public record ConviteGrupoResponse(
        Long id,
        Long grupoId,
        String grupoNome,
        Long chefeId,
        String chefeNome,
        Long aventureiroConvidadoId,
        String aventureiroConvidadoNome,
        StatusConvite status,
        Instant enviadoEm,
        Instant expiraEm
) {}
