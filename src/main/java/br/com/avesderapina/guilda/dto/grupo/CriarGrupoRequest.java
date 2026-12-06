package br.com.avesderapina.guilda.dto.grupo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record CriarGrupoRequest(
        @NotBlank(message = "Nome do grupo é obrigatório.")
        String nome,

        String descricao,

        @NotEmpty(message = "Você precisa convidar pelo menos um aventureiro para formar um novo grupo.")
        List<Long> aventureirosConvidadosIds
) {}
