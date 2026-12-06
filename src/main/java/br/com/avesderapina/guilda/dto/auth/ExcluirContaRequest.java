package br.com.avesderapina.guilda.dto.auth;

import jakarta.validation.constraints.NotBlank;

public record ExcluirContaRequest(
        @NotBlank(message = "Senha atual é obrigatória para confirmar a exclusão.")
        String senhaAtual
) {}
