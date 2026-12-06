package br.com.avesderapina.guilda.dto.missao;

import jakarta.validation.constraints.NotNull;

public record SugerirMissaoRequest(
        @NotNull(message = "Informe o grupo para o qual deseja sugerir a missão.")
        Long grupoId,

        String observacao
) {}
