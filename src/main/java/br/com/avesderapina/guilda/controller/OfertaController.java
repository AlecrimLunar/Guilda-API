package br.com.avesderapina.guilda.controller;

import br.com.avesderapina.guilda.dto.auth.MessageResponse;
import br.com.avesderapina.guilda.dto.missao.MissaoResponse;
import br.com.avesderapina.guilda.security.AuthenticatedUser;
import br.com.avesderapina.guilda.service.MissaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ofertas")
@Tag(name = "Ofertas de Missão", description = "Resposta do Chefe às ofertas diretas de missão")
public class OfertaController {

    private final MissaoService missaoService;

    public OfertaController(MissaoService missaoService) {
        this.missaoService = missaoService;
    }

    @PostMapping("/{id}/aceitar")
    @PreAuthorize("hasRole('AVENTUREIRO')")
    @Operation(summary = "Aceitar oferta direta de missão como Chefe (US026)")
    public ResponseEntity<MissaoResponse> aceitar(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(missaoService.aceitarOferta(user.getId(), id));
    }

    @PostMapping("/{id}/recusar")
    @PreAuthorize("hasRole('AVENTUREIRO')")
    @Operation(summary = "Recusar oferta direta de missão como Chefe (US026)")
    public ResponseEntity<MessageResponse> recusar(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(missaoService.recusarOferta(user.getId(), id));
    }
}
