package br.com.avesderapina.guilda.controller;

import br.com.avesderapina.guilda.dto.auth.MessageResponse;
import br.com.avesderapina.guilda.dto.notificacao.NotificacaoResponse;
import br.com.avesderapina.guilda.security.AuthenticatedUser;
import br.com.avesderapina.guilda.service.NotificacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notificacoes")
@Tag(name = "Notificações", description = "Central de notificações do usuário autenticado")
public class NotificacaoController {

    private final NotificacaoService notificacaoService;

    public NotificacaoController(NotificacaoService notificacaoService) {
        this.notificacaoService = notificacaoService;
    }

    @GetMapping
    @Operation(summary = "Listar notificações paginadas e contagem de não lidas (US032)")
    public ResponseEntity<NotificacaoResponse.NotificacoesPageResponse> listar(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(notificacaoService.listar(user.getId(), pageable));
    }

    @PatchMapping("/{id}/lida")
    @Operation(summary = "Marcar notificação específica como lida (US032)")
    public ResponseEntity<NotificacaoResponse> marcarLida(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(notificacaoService.marcarComoLida(user.getId(), id));
    }

    @PatchMapping("/ler-todas")
    @Operation(summary = "Marcar todas as notificações como lidas (US032)")
    public ResponseEntity<MessageResponse> marcarTodasComoLidas(@AuthenticationPrincipal AuthenticatedUser user) {
        int atualizadas = notificacaoService.marcarTodasComoLidas(user.getId());
        return ResponseEntity.ok(new MessageResponse(atualizadas + " notificações marcadas como lidas."));
    }
}
