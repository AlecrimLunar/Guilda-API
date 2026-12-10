package br.com.avesderapina.guilda.service;

import br.com.avesderapina.guilda.domain.grupo.GrupoAventureiros;
import br.com.avesderapina.guilda.domain.missao.Missao;
import br.com.avesderapina.guilda.domain.missao.Recompensa;
import br.com.avesderapina.guilda.domain.usuario.Aventureiro;
import br.com.avesderapina.guilda.domain.usuario.Solicitante;
import br.com.avesderapina.guilda.domain.usuario.Usuario;
import br.com.avesderapina.guilda.dto.auth.MessageResponse;
import br.com.avesderapina.guilda.dto.perfil.*;
import br.com.avesderapina.guilda.exception.DuplicateResourceException;
import br.com.avesderapina.guilda.exception.ResourceNotFoundException;
import br.com.avesderapina.guilda.repository.*;
import br.com.avesderapina.guilda.repository.spec.AventureiroSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Objects;

@Service
public class PerfilService {

    private static final String DESCRICAO_PADRAO = "Este herói é de poucas palavras";
    private static final String EMAIL_DUPLICADO_MSG = "Este e-mail já está em uso por outro usuário.";

    private final AventureiroRepository aventureiroRepository;
    private final SolicitanteRepository solicitanteRepository;
    private final UsuarioRepository usuarioRepository;
    private final GrupoRepository grupoRepository;
    private final MissaoRepository missaoRepository;
    private final StorageService storageService;

    public PerfilService(
            AventureiroRepository aventureiroRepository,
            SolicitanteRepository solicitanteRepository,
            UsuarioRepository usuarioRepository,
            GrupoRepository grupoRepository,
            MissaoRepository missaoRepository,
            StorageService storageService
    ) {
        this.aventureiroRepository = aventureiroRepository;
        this.solicitanteRepository = solicitanteRepository;
        this.usuarioRepository = usuarioRepository;
        this.grupoRepository = grupoRepository;
        this.missaoRepository = missaoRepository;
        this.storageService = storageService;
    }

    @Transactional(readOnly = true)
    public Page<AventureiroBuscaItemResponse> buscarAventureiros(String termo, Pageable pageable) {
        return aventureiroRepository
                .findAll(AventureiroSpecifications.comTermo(termo), pageable)
                .map(a -> new AventureiroBuscaItemResponse(
                        a.getId(),
                        a.getNome(),
                        a.getClasse(),
                        montarFotoUrl(a)
                ));
    }

    @Transactional(readOnly = true)
    public PerfilAventureiroResponse buscarPerfilAventureiro(Long id) {
        Aventureiro aventureiro = aventureiroRepository.findByIdAndAtivoTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aventureiro não encontrado."));

        List<GrupoAventureiros> gruposAtivos = grupoRepository
                .findAllByMembrosIdAndAtivoTrueOrderByEhGrupoSoloDescNomeAsc(aventureiro.getId());

        List<PerfilAventureiroResponse.GrupoResumoItem> grupos = gruposAtivos.stream()
                .map(g -> new PerfilAventureiroResponse.GrupoResumoItem(
                        g.getId(),
                        g.getNome(),
                        g.getFotoPerfilPath() != null ? "/grupos/" + g.getId() + "/foto" : null,
                        g.isEhGrupoSolo(),
                        Objects.equals(g.getChefe().getId(), aventureiro.getId())
                ))
                .toList();

        String descricaoExibida = (aventureiro.getDescricao() == null || aventureiro.getDescricao().isBlank())
                ? DESCRICAO_PADRAO
                : aventureiro.getDescricao();

        return new PerfilAventureiroResponse(
                aventureiro.getId(),
                aventureiro.getNome(),
                aventureiro.getClasse(),
                aventureiro.getEmail(),
                descricaoExibida,
                montarFotoUrl(aventureiro),
                aventureiro.getMissoesAceitas(),
                aventureiro.getMissoesBemSucedidas(),
                grupos
        );
    }

    @Transactional(readOnly = true)
    public PerfilSolicitanteResponse buscarPerfilSolicitante(Long id) {
        Solicitante solicitante = solicitanteRepository.findByIdAndAtivoTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Solicitante não encontrado."));

        List<Missao> missoes = missaoRepository
                .findAllBySolicitanteIdAndAtivaTrueOrderByFoiRealizadaAscCreatedAtDesc(solicitante.getId());

        List<PerfilSolicitanteResponse.MissaoCardResumo> cards = missoes.stream()
                .map(m -> new PerfilSolicitanteResponse.MissaoCardResumo(
                        m.getId(),
                        m.getNome(),
                        m.getLocal(),
                        m.getRecompensas().stream().map(Recompensa::getDescricao).toList(),
                        m.isFoiRealizada() ? "Completa" : "Ativa"
                ))
                .toList();

        return new PerfilSolicitanteResponse(
                solicitante.getId(),
                solicitante.getNome(),
                solicitante.getCidade(),
                solicitante.getEmail(),
                montarFotoUrl(solicitante),
                cards.size(),
                cards
        );
    }

    @Transactional
    public MessageResponse atualizarPerfilAventureiro(Long id, AtualizarAventureiroRequest request) {
        Aventureiro aventureiro = aventureiroRepository.findByIdAndAtivoTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aventureiro não encontrado."));

        String emailNormalizado = request.email().trim().toLowerCase();
        validarEmailDisponivelParaEdicao(emailNormalizado, id);

        aventureiro.setNome(request.nome().trim());
        aventureiro.setEmail(emailNormalizado);
        aventureiro.setDescricao(request.descricao() == null ? null : request.descricao().trim());
        return new MessageResponse("Perfil atualizado com sucesso!");
    }

    @Transactional
    public MessageResponse atualizarPerfilSolicitante(Long id, AtualizarSolicitanteRequest request) {
        Solicitante solicitante = solicitanteRepository.findByIdAndAtivoTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Solicitante não encontrado."));

        String emailNormalizado = request.email().trim().toLowerCase();
        validarEmailDisponivelParaEdicao(emailNormalizado, id);

        solicitante.setNome(request.nome().trim());
        solicitante.setEmail(emailNormalizado);
        solicitante.setCidade(request.cidade().trim());
        return new MessageResponse("Perfil atualizado com sucesso!");
    }

    @Transactional
    public MessageResponse atualizarFotoPerfil(Long usuarioId, MultipartFile arquivo) {
        Usuario usuario = usuarioRepository.findByIdAndAtivoTrue(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado."));
        String filename = storageService.salvarFotoPerfil(usuarioId, arquivo);
        usuario.setFotoPerfilPath(filename);
        return new MessageResponse("Perfil atualizado com sucesso!");
    }

    @Transactional(readOnly = true)
    public StorageService.LoadedFile carregarFotoPerfil(Long usuarioId) {
        Usuario usuario = usuarioRepository.findByIdAndAtivoTrue(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado."));
        return storageService.carregarFotoPerfil(usuario.getFotoPerfilPath());
    }

    private void validarEmailDisponivelParaEdicao(String email, Long usuarioId) {
        if (usuarioRepository.existsByEmailIgnoreCaseAndIdNot(email, usuarioId)) {
            throw new DuplicateResourceException(EMAIL_DUPLICADO_MSG);
        }
    }

    private String montarFotoUrl(Usuario usuario) {
        return usuario.getFotoPerfilPath() != null ? "/usuarios/" + usuario.getId() + "/foto" : null;
    }
}
