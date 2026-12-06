package br.com.avesderapina.guilda.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RecuperarSenhaRequest(
        @NotBlank(message = "E-mail é obrigatório.")
        @Email(message = "Insira um endereço de e-mail válido.")
        String email
) {}
