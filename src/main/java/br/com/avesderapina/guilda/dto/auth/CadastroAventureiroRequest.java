package br.com.avesderapina.guilda.dto.auth;

import br.com.avesderapina.guilda.validation.SenhaForte;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CadastroAventureiroRequest(
        @NotBlank(message = "Nome completo é obrigatório.")
        String nome,

        @NotBlank(message = "E-mail é obrigatório.")
        @Email(message = "Insira um endereço de e-mail válido.")
        String email,

        @NotBlank(message = "Classe é obrigatória.")
        String classe,

        @NotBlank(message = "Senha é obrigatória.")
        @SenhaForte
        String senha,

        @NotBlank(message = "Confirmar senha é obrigatório.")
        String confirmarSenha
) {}
