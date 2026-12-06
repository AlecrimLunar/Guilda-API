package br.com.avesderapina.guilda.controller;

import br.com.avesderapina.guilda.dto.auth.MessageResponse;
import br.com.avesderapina.guilda.dto.missao.MissaoResponse;
import br.com.avesderapina.guilda.dto.perfil.AtualizarSolicitanteRequest;
import br.com.avesderapina.guilda.dto.perfil.PerfilSolicitanteResponse;
import br.com.avesderapina.guilda.security.AuthenticatedUser;
import br.com.avesderapina.guilda.service.MissaoService;
import br.com.avesderapina.guilda.service.PerfilService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/solicitantes")
@Tag(name = "Solicitantes", description = "Perfil público e gestão de Solicitantes")
public class SolicitanteController {

    private final PerfilService perfilService;
    private final MissaoService missaoService;

    public SolicitanteController(PerfilService perfilService, MissaoService missaoService) {
        this.perfilService = perfilService;
        this.missaoService = missaoService;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Visualizar perfil público do Solicitante (US009)")
    public ResponseEntity<PerfilSolicitanteResponse> buscarPerfil(@PathVariable Long id) {
        return ResponseEntity.ok(perfilService.buscarPerfilSolicitante(id));
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('SOLICITANTE')")
    @Operation(summary = "Editar perfil do Solicitante autenticado (US011)")
    public ResponseEntity<MessageResponse> atualizarPerfil(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody AtualizarSolicitanteRequest request
    ) {
        return ResponseEntity.ok(perfilService.atualizarPerfilSolicitante(user.getId(), request));
    }

    @GetMapping("/me/missoes")
    @PreAuthorize("hasRole('SOLICITANTE')")
    @Operation(summary = "Listar missões publicadas pelo Solicitante autenticado")
    public ResponseEntity<List<MissaoResponse>> minhasMissoes(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(missaoService.listarMissoesDoSolicitante(user.getId()));
    }
}
