package br.com.avesderapina.guilda.controller;

import br.com.avesderapina.guilda.dto.auth.AlterarSenhaRequest;
import br.com.avesderapina.guilda.dto.auth.ExcluirContaRequest;
import br.com.avesderapina.guilda.dto.auth.MessageResponse;
import br.com.avesderapina.guilda.security.AuthenticatedUser;
import br.com.avesderapina.guilda.service.PerfilService;
import br.com.avesderapina.guilda.service.StorageService;
import br.com.avesderapina.guilda.service.UsuarioContaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/usuarios")
@Tag(name = "Conta de Usuário", description = "Alteração de senha, foto de perfil e exclusão de conta")
public class ContaController {

    private final UsuarioContaService usuarioContaService;
    private final PerfilService perfilService;

    public ContaController(UsuarioContaService usuarioContaService, PerfilService perfilService) {
        this.usuarioContaService = usuarioContaService;
        this.perfilService = perfilService;
    }

    @PutMapping("/me/senha")
    @Operation(summary = "Alterar senha do usuário autenticado (US012)")
    public ResponseEntity<MessageResponse> alterarSenha(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody AlterarSenhaRequest request
    ) {
        return ResponseEntity.ok(usuarioContaService.alterarSenha(user.getId(), request));
    }

    @DeleteMapping("/me")
    @Operation(summary = "Excluir conta do usuário autenticado (US014)")
    public ResponseEntity<MessageResponse> excluirConta(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody ExcluirContaRequest request
    ) {
        return ResponseEntity.ok(usuarioContaService.excluirConta(user.getId(), request));
    }

    @PutMapping(value = "/me/foto", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Enviar/atualizar foto de perfil (RNF008)")
    public ResponseEntity<MessageResponse> atualizarFoto(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestPart("arquivo") MultipartFile arquivo
    ) {
        return ResponseEntity.ok(perfilService.atualizarFotoPerfil(user.getId(), arquivo));
    }

    @GetMapping("/{id}/foto")
    @Operation(summary = "Obter foto de perfil pública de um usuário")
    public ResponseEntity<Resource> obterFoto(@PathVariable Long id) {
        StorageService.LoadedFile loaded = perfilService.carregarFotoPerfil(id);
        return ResponseEntity.ok()
                .contentType(loaded.mediaType())
                .body(loaded.resource());
    }
}
