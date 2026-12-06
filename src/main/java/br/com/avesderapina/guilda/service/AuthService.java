package br.com.avesderapina.guilda.service;

import br.com.avesderapina.guilda.domain.grupo.GrupoAventureiros;
import br.com.avesderapina.guilda.domain.usuario.Aventureiro;
import br.com.avesderapina.guilda.domain.usuario.Solicitante;
import br.com.avesderapina.guilda.domain.usuario.TokenRecuperacaoSenha;
import br.com.avesderapina.guilda.domain.usuario.Usuario;
import br.com.avesderapina.guilda.dto.auth.*;
import br.com.avesderapina.guilda.exception.BusinessRuleException;
import br.com.avesderapina.guilda.exception.DuplicateResourceException;
import br.com.avesderapina.guilda.exception.InvalidCredentialsException;
import br.com.avesderapina.guilda.exception.ResourceNotFoundException;
import br.com.avesderapina.guilda.repository.AventureiroRepository;
import br.com.avesderapina.guilda.repository.GrupoRepository;
import br.com.avesderapina.guilda.repository.SolicitanteRepository;
import br.com.avesderapina.guilda.repository.TokenRecuperacaoRepository;
import br.com.avesderapina.guilda.repository.UsuarioRepository;
import br.com.avesderapina.guilda.security.AuthenticatedUser;
import br.com.avesderapina.guilda.security.JwtService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final String EMAIL_DUPLICADO_MSG = "Este e-mail já está em uso por outro usuário.";
    private static final String CREDENCIAIS_INVALIDAS_MSG = "E-mail ou senha incorretos.";

    private final UsuarioRepository usuarioRepository;
    private final SolicitanteRepository solicitanteRepository;
    private final AventureiroRepository aventureiroRepository;
    private final GrupoRepository grupoRepository;
    private final TokenRecuperacaoRepository tokenRecuperacaoRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            SolicitanteRepository solicitanteRepository,
            AventureiroRepository aventureiroRepository,
            GrupoRepository grupoRepository,
            TokenRecuperacaoRepository tokenRecuperacaoRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.solicitanteRepository = solicitanteRepository;
        this.aventureiroRepository = aventureiroRepository;
        this.grupoRepository = grupoRepository;
        this.tokenRecuperacaoRepository = tokenRecuperacaoRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public MessageResponse cadastrarSolicitante(CadastroSolicitanteRequest request) {
        validarConfirmacaoSenha(request.senha(), request.confirmarSenha(), "As senhas não coincidem.");
        String emailNormalizado = normalizarEmail(request.email());
        validarEmailDisponivel(emailNormalizado);

        Solicitante solicitante = new Solicitante();
        solicitante.setNome(request.nome().trim());
        solicitante.setEmail(emailNormalizado);
        solicitante.setCidade(request.cidade().trim());
        solicitante.setSenhaHash(passwordEncoder.encode(request.senha()));
        solicitanteRepository.save(solicitante);

        return new MessageResponse("Cadastro realizado com sucesso!");
    }

    @Transactional
    public MessageResponse cadastrarAventureiro(CadastroAventureiroRequest request) {
        validarConfirmacaoSenha(request.senha(), request.confirmarSenha(), "As senhas não coincidem.");
        String emailNormalizado = normalizarEmail(request.email());
        validarEmailDisponivel(emailNormalizado);

        Aventureiro aventureiro = new Aventureiro();
        aventureiro.setNome(request.nome().trim());
        aventureiro.setEmail(emailNormalizado);
        aventureiro.setClasse(request.classe().trim());
        aventureiro.setSenhaHash(passwordEncoder.encode(request.senha()));
        aventureiro.setMissoesAceitas(0);
        aventureiro.setMissoesBemSucedidas(0);
        Aventureiro salvo = aventureiroRepository.save(aventureiro);

        GrupoAventureiros grupoSolo = new GrupoAventureiros();
        grupoSolo.setNome("Grupo Solo - " + salvo.getNome());
        grupoSolo.setDescricao("Grupo solo padrão de " + salvo.getNome());
        grupoSolo.setEhGrupoSolo(true);
        grupoSolo.setChefe(salvo);
        grupoSolo.adicionarMembro(salvo);
        grupoRepository.save(grupoSolo);

        return new MessageResponse("Cadastro realizado com sucesso! Bem-vindo à guilda.");
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String emailNormalizado = normalizarEmail(request.email());
        Usuario usuario = usuarioRepository.findByEmailIgnoreCaseAndAtivoTrue(emailNormalizado)
                .orElseThrow(() -> new InvalidCredentialsException(CREDENCIAIS_INVALIDAS_MSG));

        if (!passwordEncoder.matches(request.senha(), usuario.getSenhaHash())) {
            throw new InvalidCredentialsException(CREDENCIAIS_INVALIDAS_MSG);
        }

        String token = jwtService.generateToken(new AuthenticatedUser(usuario));
        return new AuthResponse(
                token,
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getTipo(),
                "Login realizado com sucesso."
        );
    }

    @Transactional
    public MessageResponse logout(Long usuarioId) {
        Usuario usuario = usuarioRepository.findByIdAndAtivoTrue(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado."));
        usuario.incrementarTokenVersion();
        return new MessageResponse("Sessão encerrada com sucesso.");
    }

    @Transactional
    public MessageResponse solicitarRecuperacaoSenha(RecuperarSenhaRequest request) {
        String emailNormalizado = normalizarEmail(request.email());
        usuarioRepository.findByEmailIgnoreCaseAndAtivoTrue(emailNormalizado).ifPresent(usuario -> {
            String rawToken = UUID.randomUUID().toString();
            TokenRecuperacaoSenha tokenEntity = new TokenRecuperacaoSenha();
            tokenEntity.setUsuario(usuario);
            tokenEntity.setTokenHash(hashSha256(rawToken));
            tokenEntity.setExpiraEm(Instant.now().plus(30, ChronoUnit.MINUTES));
            tokenRecuperacaoRepository.save(tokenEntity);
            log.info("Token de recuperação gerado para usuário id={} (expira em 30 min).", usuario.getId());
        });

        return new MessageResponse("Se o e-mail estiver cadastrado, enviaremos instruções para redefinição de senha.");
    }

    @Transactional
    public MessageResponse redefinirSenha(RedefinirSenhaRequest request) {
        validarConfirmacaoSenha(
                request.novaSenha(),
                request.confirmarNovaSenha(),
                "A nova senha e a confirmação não coincidem."
        );

        TokenRecuperacaoSenha tokenEntity = tokenRecuperacaoRepository.findByTokenHash(hashSha256(request.token().trim()))
                .orElseThrow(() -> new BusinessRuleException("Token de recuperação inválido ou expirado."));

        if (tokenEntity.isUtilizado() || tokenEntity.isExpirado(Instant.now())) {
            throw new BusinessRuleException("Token de recuperação inválido ou expirado.");
        }

        Usuario usuario = tokenEntity.getUsuario();
        if (!usuario.isAtivo()) {
            throw new BusinessRuleException("Conta inativa não pode ter a senha redefinida.");
        }

        usuario.setSenhaHash(passwordEncoder.encode(request.novaSenha()));
        usuario.incrementarTokenVersion();
        tokenEntity.setUtilizado(true);

        return new MessageResponse("Sua senha foi redefinida com segurança.");
    }

    private void validarEmailDisponivel(String email) {
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException(EMAIL_DUPLICADO_MSG);
        }
    }

    private void validarConfirmacaoSenha(String senha, String confirmacao, String mensagem) {
        if (!senha.equals(confirmacao)) {
            throw new BusinessRuleException(mensagem);
        }
    }

    private String normalizarEmail(String email) {
        return email.trim().toLowerCase();
    }

    public static String hashSha256(String valor) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(valor.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("Algoritmo SHA-256 indisponível.", ex);
        }
    }
}
