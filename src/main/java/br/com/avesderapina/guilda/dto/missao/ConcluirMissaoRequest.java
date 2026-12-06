package br.com.avesderapina.guilda.dto.missao;

import jakarta.validation.constraints.NotNull;

public record ConcluirMissaoRequest(
        @NotNull(message = "Informe se a missão foi realizada com sucesso.")
        Boolean realizadaComSucesso,

        Long grupoQueConcluiuId
) {}
