package br.com.avesderapina.guilda.controller;

import br.com.avesderapina.guilda.dto.auth.*;
import br.com.avesderapina.guilda.security.AuthenticatedUser;
import br.com.avesderapina.guilda.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@Tag(name = "Autenticação", description = "Cadastro, login JWT, logout e recuperação de senha")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/cadastro/solicitante")
    @Operation(summary = "Cadastrar Solicitante (US001)")
    public ResponseEntity<MessageResponse> cadastrarSolicitante(@Valid @RequestBody CadastroSolicitanteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.cadastrarSolicitante(request));
    }

    @PostMapping("/cadastro/aventureiro")
    @Operation(summary = "Cadastrar Aventureiro e gerar grupo solo automático (US002)")
    public ResponseEntity<MessageResponse> cadastrarAventureiro(@Valid @RequestBody CadastroAventureiroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.cadastrarAventureiro(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Autenticar usuário e gerar token JWT (US003 / US004)")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/logout")
    @Operation(summary = "Encerrar sessão invalidando tokens emitidos (US005)")
    public ResponseEntity<MessageResponse> logout(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(authService.logout(user.getId()));
    }

    @PostMapping("/recuperar-senha")
    @Operation(summary = "Solicitar recuperação de senha (US013)")
    public ResponseEntity<MessageResponse> recuperarSenha(@Valid @RequestBody RecuperarSenhaRequest request) {
        return ResponseEntity.ok(authService.solicitarRecuperacaoSenha(request));
    }

    @PostMapping("/redefinir-senha")
    @Operation(summary = "Redefinir senha com token temporário (US013)")
    public ResponseEntity<MessageResponse> redefinirSenha(@Valid @RequestBody RedefinirSenhaRequest request) {
        return ResponseEntity.ok(authService.redefinirSenha(request));
    }
}
