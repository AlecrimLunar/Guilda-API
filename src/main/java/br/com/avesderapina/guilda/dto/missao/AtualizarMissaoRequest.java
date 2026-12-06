package br.com.avesderapina.guilda.dto.missao;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record AtualizarMissaoRequest(
        @NotBlank(message = "Nome da missão é obrigatório.")
        String nome,

        @NotBlank(message = "Objetivo é obrigatório.")
        String objetivo,

        @NotBlank(message = "Local é obrigatório.")
        String local,

        List<String> recompensas
) {}
