package br.com.avesderapina.guilda.controller;

import br.com.avesderapina.guilda.dto.auth.MessageResponse;
import br.com.avesderapina.guilda.dto.missao.*;
import br.com.avesderapina.guilda.security.AuthenticatedUser;
import br.com.avesderapina.guilda.service.MissaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/missoes")
@Tag(name = "Missões", description = "Quadro de missões, busca avançada, aceite, sugestões, ofertas e conclusão")
public class MissaoController {

    private final MissaoService missaoService;

    public MissaoController(MissaoService missaoService) {
        this.missaoService = missaoService;
    }

    @GetMapping
    @Operation(summary = "Listar e buscar missões com filtros avançados e paginação (US029 / US034)")
    public ResponseEntity<Page<MissaoResponse>> buscarMissoes(
            @RequestParam(required = false) String termo,
            @RequestParam(required = false) String local,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Boolean comRecompensa,
            @PageableDefault(size = 12, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(missaoService.buscarComFiltros(termo, local, status, comRecompensa, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Visualizar detalhes completos de uma missão (US020)")
    public ResponseEntity<MissaoResponse> buscarPorId(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(missaoService.buscarPorId(id, user != null ? user.getId() : null));
    }

    @PostMapping
    @PreAuthorize("hasRole('SOLICITANTE')")
    @Operation(summary = "Criar e publicar uma nova missão (US019)")
    public ResponseEntity<MissaoResponse> criarMissao(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody CriarMissaoRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(missaoService.criarMissao(user.getId(), request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SOLICITANTE')")
    @Operation(summary = "Editar uma missão publicada ainda não concluída (US021)")
    public ResponseEntity<MissaoResponse> editarMissao(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id,
            @Valid @RequestBody AtualizarMissaoRequest request
    ) {
        return ResponseEntity.ok(missaoService.editarMissao(user.getId(), id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SOLICITANTE')")
    @Operation(summary = "Cancelar/excluir uma missão ainda não concluída (US021)")
    public ResponseEntity<MessageResponse> cancelarMissao(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(missaoService.cancelarMissao(user.getId(), id));
    }

    @PostMapping("/{id}/aceitar")
    @PreAuthorize("hasRole('AVENTUREIRO')")
    @Operation(summary = "Aceitar missão pelo grupo solo ou grupo chefiado (US024 / US034)")
    public ResponseEntity<MissaoResponse> aceitarMissao(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id,
            @RequestBody(required = false) AceitarMissaoRequest request
    ) {
        return ResponseEntity.ok(missaoService.aceitarMissao(user.getId(), id, request));
    }

    @PostMapping("/{id}/desistir")
    @PreAuthorize("hasRole('AVENTUREIRO')")
    @Operation(summary = "Desistir de missão aceita pelo grupo como Chefe (US027)")
    public ResponseEntity<MessageResponse> desistirMissao(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id,
            @RequestBody(required = false) AceitarMissaoRequest request
    ) {
        return ResponseEntity.ok(missaoService.desistirMissao(user.getId(), id, request));
    }

    @PostMapping("/{id}/sugestoes")
    @PreAuthorize("hasRole('AVENTUREIRO')")
    @Operation(summary = "Sugerir missão ao Chefe do grupo (US025)")
    public ResponseEntity<MessageResponse> sugerirMissao(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id,
            @Valid @RequestBody SugerirMissaoRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(missaoService.sugerirMissao(user.getId(), id, request));
    }

    @PostMapping("/{id}/ofertas")
    @PreAuthorize("hasRole('SOLICITANTE')")
    @Operation(summary = "Ofertar missão diretamente para grupos específicos (US022)")
    public ResponseEntity<MessageResponse> ofertarMissao(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id,
            @Valid @RequestBody OfertarMissaoRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(missaoService.ofertarMissao(user.getId(), id, request));
    }

    @PatchMapping("/{id}/concluir")
    @PreAuthorize("hasRole('SOLICITANTE')")
    @Operation(summary = "Registrar conclusão da missão e grupo vencedor (US023)")
    public ResponseEntity<MissaoResponse> concluirMissao(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id,
            @Valid @RequestBody ConcluirMissaoRequest request
    ) {
        return ResponseEntity.ok(missaoService.concluirMissao(user.getId(), id, request));
    }
}
