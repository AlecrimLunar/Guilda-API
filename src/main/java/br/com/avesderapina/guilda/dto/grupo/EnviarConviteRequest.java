package br.com.avesderapina.guilda.dto.grupo;

import jakarta.validation.constraints.NotNull;

public record EnviarConviteRequest(
        @NotNull(message = "Informe o aventureiro a convidar.")
        Long aventureiroId
) {}
