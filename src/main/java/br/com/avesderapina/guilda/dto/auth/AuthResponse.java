package br.com.avesderapina.guilda.dto.auth;

import br.com.avesderapina.guilda.domain.usuario.TipoUsuario;

public record AuthResponse(
        String token,
        Long usuarioId,
        String nome,
        String email,
        TipoUsuario tipo,
        String message
) {}
