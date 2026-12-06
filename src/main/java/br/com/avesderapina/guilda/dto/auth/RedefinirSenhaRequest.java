package br.com.avesderapina.guilda.dto.auth;

import br.com.avesderapina.guilda.validation.SenhaForte;
import jakarta.validation.constraints.NotBlank;

public record RedefinirSenhaRequest(
        @NotBlank(message = "Token é obrigatório.")
        String token,

        @NotBlank(message = "Nova senha é obrigatória.")
        @SenhaForte
        String novaSenha,

        @NotBlank(message = "Confirmação de nova senha é obrigatória.")
        String confirmarNovaSenha
) {}
