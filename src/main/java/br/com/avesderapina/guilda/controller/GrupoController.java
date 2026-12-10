package br.com.avesderapina.guilda.controller;

import br.com.avesderapina.guilda.dto.auth.MessageResponse;
import br.com.avesderapina.guilda.dto.grupo.*;
import br.com.avesderapina.guilda.security.AuthenticatedUser;
import br.com.avesderapina.guilda.service.GrupoService;
import br.com.avesderapina.guilda.service.StorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/grupos")
@Tag(name = "Grupos", description = "Busca, criação e gerenciamento de Grupos de Aventureiros")
public class GrupoController {

    private final GrupoService grupoService;

    public GrupoController(GrupoService grupoService) {
        this.grupoService = grupoService;
    }

    @GetMapping
    @Operation(summary = "Buscar grupos com filtros avançados e paginação (US030)")
    public ResponseEntity<Page<GrupoBuscaItemResponse>> buscarGrupos(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) String classe,
            @RequestParam(required = false) Integer minMissoesConcluidas,
            @RequestParam(required = false, defaultValue = "false") Boolean incluirSolo,
            @PageableDefault(size = 12, sort = "nome") Pageable pageable
    ) {
        return ResponseEntity.ok(grupoService.buscarComFiltros(nome, classe, minMissoesConcluidas, incluirSolo, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Visualizar perfil público do grupo (US015)")
    public ResponseEntity<GrupoResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(grupoService.buscarPorId(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('AVENTUREIRO')")
    @Operation(summary = "Criar novo grupo convidando aventureiros (US006)")
    public ResponseEntity<GrupoResponse> criarGrupo(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody CriarGrupoRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(grupoService.criarGrupo(user.getId(), request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('AVENTUREIRO')")
    @Operation(summary = "Editar nome e descrição do grupo como Chefe (US016)")
    public ResponseEntity<GrupoResponse> editarGrupo(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id,
            @Valid @RequestBody AtualizarGrupoRequest request
    ) {
        return ResponseEntity.ok(grupoService.editarGrupo(user.getId(), id, request));
    }

    @PutMapping(value = "/{id}/foto", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('AVENTUREIRO')")
    @Operation(summary = "Enviar ou atualizar foto do grupo como Chefe")
    public ResponseEntity<MessageResponse> atualizarFotoGrupo(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id,
            @RequestPart("arquivo") MultipartFile arquivo
    ) {
        return ResponseEntity.ok(grupoService.atualizarFotoGrupo(user.getId(), id, arquivo));
    }

    @GetMapping("/{id}/foto")
    @Operation(summary = "Obter foto pública do grupo")
    public ResponseEntity<Resource> obterFotoGrupo(@PathVariable Long id) {
        StorageService.LoadedFile loaded = grupoService.carregarFotoGrupo(id);
        return ResponseEntity.ok()
                .contentType(loaded.mediaType())
                .body(loaded.resource());
    }

    @PostMapping("/{id}/convites")
    @PreAuthorize("hasRole('AVENTUREIRO')")
    @Operation(summary = "Enviar novo convite de grupo como Chefe (US016)")
    public ResponseEntity<ConviteGrupoResponse> enviarConvite(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id,
            @Valid @RequestBody EnviarConviteRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(grupoService.enviarConvite(user.getId(), id, request));
    }

    @DeleteMapping("/{id}/membros/{aventureiroId}")
    @PreAuthorize("hasRole('AVENTUREIRO')")
    @Operation(summary = "Remover membro do grupo como Chefe (US016)")
    public ResponseEntity<MessageResponse> removerMembro(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id,
            @PathVariable Long aventureiroId
    ) {
        return ResponseEntity.ok(grupoService.removerMembro(user.getId(), id, aventureiroId));
    }

    @PutMapping("/{id}/chefe")
    @PreAuthorize("hasRole('AVENTUREIRO')")
    @Operation(summary = "Transferir chefia do grupo (US016)")
    public ResponseEntity<GrupoResponse> transferirChefia(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id,
            @Valid @RequestBody TransferirChefiaRequest request
    ) {
        return ResponseEntity.ok(grupoService.transferirChefia(user.getId(), id, request));
    }

    @PostMapping("/{id}/sair")
    @PreAuthorize("hasRole('AVENTUREIRO')")
    @Operation(summary = "Sair de um grupo de aventureiros (US017)")
    public ResponseEntity<MessageResponse> sairDoGrupo(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(grupoService.sairDoGrupo(user.getId(), id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('AVENTUREIRO')")
    @Operation(summary = "Dissolver manualmente um grupo como Chefe (US018)")
    public ResponseEntity<MessageResponse> dissolverGrupo(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(grupoService.dissolverGrupo(user.getId(), id));
    }
}
