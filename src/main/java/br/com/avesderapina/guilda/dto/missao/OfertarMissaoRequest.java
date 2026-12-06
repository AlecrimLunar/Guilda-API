package br.com.avesderapina.guilda.dto.missao;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record OfertarMissaoRequest(
        @NotEmpty(message = "Selecione ao menos um grupo para ofertar a missão.")
        List<Long> grupoIds
) {}
