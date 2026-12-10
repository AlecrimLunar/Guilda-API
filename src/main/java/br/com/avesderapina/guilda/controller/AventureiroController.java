package br.com.avesderapina.guilda.controller;

import br.com.avesderapina.guilda.dto.auth.MessageResponse;
import br.com.avesderapina.guilda.dto.missao.PainelAventureiroResponse;
import br.com.avesderapina.guilda.dto.perfil.AtualizarAventureiroRequest;
import br.com.avesderapina.guilda.dto.perfil.AventureiroBuscaItemResponse;
import br.com.avesderapina.guilda.dto.perfil.PerfilAventureiroResponse;
import br.com.avesderapina.guilda.security.AuthenticatedUser;
import br.com.avesderapina.guilda.service.MissaoService;
import br.com.avesderapina.guilda.service.PerfilService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/aventureiros")
@Tag(name = "Aventureiros", description = "Perfil público, edição e painel do Aventureiro")
public class AventureiroController {

    private final PerfilService perfilService;
    private final MissaoService missaoService;

    public AventureiroController(PerfilService perfilService, MissaoService missaoService) {
        this.perfilService = perfilService;
        this.missaoService = missaoService;
    }

    @GetMapping
    @Operation(summary = "Pesquisar aventureiros por nome, classe ou ID")
    public ResponseEntity<Page<AventureiroBuscaItemResponse>> buscarAventureiros(
            @RequestParam(required = false) String termo,
            @PageableDefault(size = 10, sort = "nome") Pageable pageable
    ) {
        return ResponseEntity.ok(perfilService.buscarAventureiros(termo, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Visualizar perfil público do Aventureiro (US008)")
    public ResponseEntity<PerfilAventureiroResponse> buscarPerfil(@PathVariable Long id) {
        return ResponseEntity.ok(perfilService.buscarPerfilAventureiro(id));
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('AVENTUREIRO')")
    @Operation(summary = "Editar perfil do Aventureiro autenticado (US010)")
    public ResponseEntity<MessageResponse> atualizarPerfil(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody AtualizarAventureiroRequest request
    ) {
        return ResponseEntity.ok(perfilService.atualizarPerfilAventureiro(user.getId(), request));
    }

    @GetMapping("/me/painel")
    @PreAuthorize("hasRole('AVENTUREIRO')")
    @Operation(summary = "Carregar painel do Aventureiro (US028)")
    public ResponseEntity<PainelAventureiroResponse> carregarPainel(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(missaoService.carregarPainelAventureiro(user.getId()));
    }
}
