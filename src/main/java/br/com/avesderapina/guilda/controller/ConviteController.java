package br.com.avesderapina.guilda.controller;

import br.com.avesderapina.guilda.dto.auth.MessageResponse;
import br.com.avesderapina.guilda.dto.grupo.ConviteGrupoResponse;
import br.com.avesderapina.guilda.security.AuthenticatedUser;
import br.com.avesderapina.guilda.service.ConviteGrupoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/convites")
@Tag(name = "Convites", description = "Listagem e resposta a convites de grupos")
public class ConviteController {

    private final ConviteGrupoService conviteGrupoService;

    public ConviteController(ConviteGrupoService conviteGrupoService) {
        this.conviteGrupoService = conviteGrupoService;
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('AVENTUREIRO')")
    @Operation(summary = "Listar convites pendentes do aventureiro autenticado (US007)")
    public ResponseEntity<List<ConviteGrupoResponse>> listarPendentes(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(conviteGrupoService.listarPendentes(user.getId()));
    }

    @PostMapping("/{id}/aceitar")
    @PreAuthorize("hasRole('AVENTUREIRO')")
    @Operation(summary = "Aceitar convite de grupo (US007)")
    public ResponseEntity<MessageResponse> aceitar(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(conviteGrupoService.aceitarConvite(user.getId(), id));
    }

    @PostMapping("/{id}/recusar")
    @PreAuthorize("hasRole('AVENTUREIRO')")
    @Operation(summary = "Recusar convite de grupo (US007)")
    public ResponseEntity<MessageResponse> recusar(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(conviteGrupoService.recusarConvite(user.getId(), id));
    }
}
