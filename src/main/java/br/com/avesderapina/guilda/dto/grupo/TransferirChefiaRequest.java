package br.com.avesderapina.guilda.dto.grupo;

import jakarta.validation.constraints.NotNull;

public record TransferirChefiaRequest(
        @NotNull(message = "Informe o novo chefe do grupo.")
        Long novoChefeId
) {}
