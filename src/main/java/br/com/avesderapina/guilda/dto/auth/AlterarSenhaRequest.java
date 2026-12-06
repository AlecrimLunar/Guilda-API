package br.com.avesderapina.guilda.dto.auth;

import br.com.avesderapina.guilda.validation.SenhaForte;
import jakarta.validation.constraints.NotBlank;

public record AlterarSenhaRequest(
        @NotBlank(message = "Senha atual é obrigatória.")
        String senhaAtual,

        @NotBlank(message = "Nova senha é obrigatória.")
        @SenhaForte
        String novaSenha,

        @NotBlank(message = "Confirmação de nova senha é obrigatória.")
        String confirmarNovaSenha
) {}
