package br.com.avesderapina.guilda.dto.perfil;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record AtualizarAventureiroRequest(
        @NotBlank(message = "Nome completo é obrigatório.")
        String nome,

        @NotBlank(message = "E-mail é obrigatório.")
        @Email(message = "Insira um endereço de e-mail válido.")
        String email,

        String descricao
) {}
