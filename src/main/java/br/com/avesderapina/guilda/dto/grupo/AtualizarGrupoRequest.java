package br.com.avesderapina.guilda.dto.grupo;

import jakarta.validation.constraints.NotBlank;

public record AtualizarGrupoRequest(
        @NotBlank(message = "Nome do grupo é obrigatório.")
        String nome,

        String descricao
) {}
