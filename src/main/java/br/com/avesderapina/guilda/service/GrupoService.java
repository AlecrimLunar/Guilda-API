package br.com.avesderapina.guilda.service;

import br.com.avesderapina.guilda.domain.grupo.ConviteGrupo;
import br.com.avesderapina.guilda.domain.grupo.GrupoAventureiros;
import br.com.avesderapina.guilda.domain.grupo.StatusConvite;
import br.com.avesderapina.guilda.domain.missao.Missao;
import br.com.avesderapina.guilda.domain.notificacao.TipoNotificacao;
import br.com.avesderapina.guilda.domain.usuario.Aventureiro;
import br.com.avesderapina.guilda.dto.auth.MessageResponse;
import br.com.avesderapina.guilda.dto.grupo.*;
import br.com.avesderapina.guilda.exception.BusinessRuleException;
import br.com.avesderapina.guilda.exception.DuplicateResourceException;
import br.com.avesderapina.guilda.exception.ForbiddenOperationException;
import br.com.avesderapina.guilda.exception.ResourceNotFoundException;
import br.com.avesderapina.guilda.repository.AventureiroRepository;
import br.com.avesderapina.guilda.repository.ConviteGrupoRepository;
import br.com.avesderapina.guilda.repository.GrupoRepository;
import br.com.avesderapina.guilda.repository.MissaoRepository;
import br.com.avesderapina.guilda.repository.spec.GrupoSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
public class GrupoService {

    private final GrupoRepository grupoRepository;
    private final AventureiroRepository aventureiroRepository;
    private final ConviteGrupoRepository conviteGrupoRepository;
    private final MissaoRepository missaoRepository;
    private final NotificacaoService notificacaoService;
    private final StorageService storageService;

    public GrupoService(
            GrupoRepository grupoRepository,
            AventureiroRepository aventureiroRepository,
            ConviteGrupoRepository conviteGrupoRepository,
            MissaoRepository missaoRepository,
            NotificacaoService notificacaoService,
            StorageService storageService
    ) {
        this.grupoRepository = grupoRepository;
        this.aventureiroRepository = aventureiroRepository;
        this.conviteGrupoRepository = conviteGrupoRepository;
        this.missaoRepository = missaoRepository;
        this.notificacaoService = notificacaoService;
        this.storageService = storageService;
    }

    @Transactional
    public GrupoResponse criarGrupo(Long criadorId, CriarGrupoRequest request) {
        Aventureiro criador = buscarAventureiroAtivo(criadorId);

        Set<Long> convidadosIds = new LinkedHashSet<>(request.aventureirosConvidadosIds());
        convidadosIds.remove(criadorId);
        if (convidadosIds.isEmpty()) {
            throw new BusinessRuleException("Você precisa convidar pelo menos um aventureiro para formar um novo grupo.");
        }

        List<Aventureiro> convidados = aventureiroRepository.findAllByIdInAndAtivoTrue(convidadosIds);
        if (convidados.size() != convidadosIds.size()) {
            throw new ResourceNotFoundException("Um ou mais aventureiros convidados não foram encontrados.");
        }

        GrupoAventureiros grupo = new GrupoAventureiros();
        grupo.setNome(request.nome().trim());
        grupo.setDescricao(request.descricao() == null ? null : request.descricao().trim());
        grupo.setEhGrupoSolo(false);
        grupo.setChefe(criador);
        grupo.adicionarMembro(criador);
        GrupoAventureiros salvo = grupoRepository.save(grupo);

        for (Aventureiro convidado : convidados) {
            ConviteGrupo convite = new ConviteGrupo();
            convite.setGrupo(salvo);
            convite.setAventureiroConvidado(convidado);
            conviteGrupoRepository.save(convite);

            notificacaoService.notificar(
                    convidado,
                    TipoNotificacao.CONVITE_GRUPO_RECEBIDO,
                    criador.getNome() + " convidou você para o grupo \"" + salvo.getNome() + "\".",
                    "/convites"
            );
        }

        return mapearGrupoResponse(salvo);
    }

    @Transactional(readOnly = true)
    public GrupoResponse buscarPorId(Long grupoId) {
        GrupoAventureiros grupo = buscarGrupoAtivo(grupoId);
        return mapearGrupoResponse(grupo);
    }

    @Transactional(readOnly = true)
    public Page<GrupoBuscaItemResponse> buscarComFiltros(
            String nome,
            String classe,
            Integer minMissoesConcluidas,
            Boolean incluirSolo,
            Pageable pageable
    ) {
        return grupoRepository
                .findAll(GrupoSpecifications.comFiltros(nome, classe, minMissoesConcluidas, incluirSolo), pageable)
                .map(g -> new GrupoBuscaItemResponse(
                        g.getId(),
                        g.getNome(),
                        g.getDescricao(),
                        montarFotoGrupoUrl(g),
                        g.isEhGrupoSolo(),
                        g.getChefe().getId(),
                        g.getChefe().getNome(),
                        g.getMembros().size(),
                        g.getMissoesAceitas(),
                        g.getMissoesBemSucedidas()
                ));
    }

    @Transactional
    public GrupoResponse editarGrupo(Long usuarioId, Long grupoId, AtualizarGrupoRequest request) {
        GrupoAventureiros grupo = buscarGrupoAtivo(grupoId);
        exigirChefe(grupo, usuarioId);

        grupo.setNome(request.nome().trim());
        grupo.setDescricao(request.descricao() == null ? null : request.descricao().trim());
        return mapearGrupoResponse(grupo);
    }

    @Transactional
    public MessageResponse atualizarFotoGrupo(Long chefeId, Long grupoId, MultipartFile arquivo) {
        GrupoAventureiros grupo = buscarGrupoAtivo(grupoId);
        exigirChefe(grupo, chefeId);
        String filename = storageService.salvarFotoGrupo(grupoId, arquivo);
        grupo.setFotoPerfilPath(filename);
        return new MessageResponse("Foto do grupo atualizada com sucesso!");
    }

    @Transactional(readOnly = true)
    public StorageService.LoadedFile carregarFotoGrupo(Long grupoId) {
        GrupoAventureiros grupo = buscarGrupoAtivo(grupoId);
        return storageService.carregarFotoPerfil(grupo.getFotoPerfilPath());
    }

    @Transactional
    public ConviteGrupoResponse enviarConvite(Long chefeId, Long grupoId, EnviarConviteRequest request) {
        GrupoAventureiros grupo = buscarGrupoAtivo(grupoId);
        exigirChefe(grupo, chefeId);

        if (grupo.isEhGrupoSolo()) {
            throw new BusinessRuleException("Grupos solo não podem receber novos membros. Crie um novo grupo.");
        }

        Aventureiro convidado = buscarAventureiroAtivo(request.aventureiroId());
        if (grupo.getMembros().stream().anyMatch(m -> Objects.equals(m.getId(), convidado.getId()))) {
            throw new DuplicateResourceException("Este aventureiro já faz parte do grupo.");
        }
        if (conviteGrupoRepository.existsByGrupoIdAndAventureiroConvidadoIdAndStatus(
                grupoId, convidado.getId(), StatusConvite.PENDENTE)) {
            throw new DuplicateResourceException("Já existe um convite pendente para este aventureiro.");
        }

        ConviteGrupo convite = new ConviteGrupo();
        convite.setGrupo(grupo);
        convite.setAventureiroConvidado(convidado);
        ConviteGrupo salvo = conviteGrupoRepository.save(convite);

        notificacaoService.notificar(
                convidado,
                TipoNotificacao.CONVITE_GRUPO_RECEBIDO,
                grupo.getChefe().getNome() + " convidou você para o grupo \"" + grupo.getNome() + "\".",
                "/convites"
        );

        return new ConviteGrupoResponse(
                salvo.getId(),
                grupo.getId(),
                grupo.getNome(),
                grupo.getChefe().getId(),
                grupo.getChefe().getNome(),
                convidado.getId(),
                convidado.getNome(),
                salvo.getStatus(),
                salvo.getEnviadoEm(),
                salvo.getExpiraEm()
        );
    }

    @Transactional
    public MessageResponse removerMembro(Long chefeId, Long grupoId, Long membroId) {
        GrupoAventureiros grupo = buscarGrupoAtivo(grupoId);
        exigirChefe(grupo, chefeId);

        if (Objects.equals(chefeId, membroId)) {
            throw new BusinessRuleException("O chefe não pode remover a si mesmo. Transfira a chefia ou dissolva o grupo.");
        }

        Aventureiro membro = grupo.getMembros().stream()
                .filter(m -> Objects.equals(m.getId(), membroId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Membro não encontrado neste grupo."));

        long convitesPendentes = conviteGrupoRepository.countByGrupoIdAndStatus(grupoId, StatusConvite.PENDENTE);
        if (grupo.getMembros().size() - 1 <= 1 && convitesPendentes == 0) {
            throw new BusinessRuleException("Não é possível remover o último integrante sem dissolver o grupo.");
        }

        grupo.removerMembro(membro);
        notificacaoService.notificar(
                membro,
                TipoNotificacao.MEMBRO_REMOVIDO_GRUPO,
                "Você foi removido do grupo \"" + grupo.getNome() + "\".",
                "/grupos"
        );
        return new MessageResponse("Membro removido do grupo com sucesso.");
    }

    @Transactional
    public GrupoResponse transferirChefia(Long chefeAtualId, Long grupoId, TransferirChefiaRequest request) {
        GrupoAventureiros grupo = buscarGrupoAtivo(grupoId);
        exigirChefe(grupo, chefeAtualId);

        if (grupo.isEhGrupoSolo()) {
            throw new BusinessRuleException("Não é possível transferir a liderança de um grupo solo.");
        }
        if (Objects.equals(chefeAtualId, request.novoChefeId())) {
            throw new BusinessRuleException("Você já é o chefe deste grupo.");
        }

        Aventureiro novoChefe = grupo.getMembros().stream()
                .filter(m -> Objects.equals(m.getId(), request.novoChefeId()) && m.isAtivo())
                .findFirst()
                .orElseThrow(() -> new BusinessRuleException("O novo chefe deve ser um membro ativo do grupo."));

        grupo.setChefe(novoChefe);
        notificacaoService.notificarGrupo(
                grupo,
                TipoNotificacao.LIDERANCA_TRANSFERIDA,
                novoChefe.getNome() + " agora é o Chefe do grupo \"" + grupo.getNome() + "\".",
                "/grupos/" + grupo.getId(),
                null
        );
        return mapearGrupoResponse(grupo);
    }

    @Transactional
    public MessageResponse sairDoGrupo(Long aventureiroId, Long grupoId) {
        GrupoAventureiros grupo = buscarGrupoAtivo(grupoId);
        if (grupo.isEhGrupoSolo()) {
            throw new BusinessRuleException("Você não pode sair do seu grupo solo padrão.");
        }

        Aventureiro membro = grupo.getMembros().stream()
                .filter(m -> Objects.equals(m.getId(), aventureiroId))
                .findFirst()
                .orElseThrow(() -> new BusinessRuleException("Você não faz parte deste grupo."));

        if (Objects.equals(grupo.getChefe().getId(), aventureiroId)) {
            if (grupo.getMembros().size() > 1) {
                throw new BusinessRuleException("Transfira a liderança para outro membro ou dissolva o grupo antes de sair.");
            }
            dissolverInternamente(grupo, "O grupo \"" + grupo.getNome() + "\" foi dissolvido.");
            return new MessageResponse("Grupo dissolvido com sucesso.");
        }

        grupo.removerMembro(membro);
        long convitesPendentes = conviteGrupoRepository.countByGrupoIdAndStatus(grupoId, StatusConvite.PENDENTE);
        if (grupo.getMembros().size() <= 1 && convitesPendentes == 0) {
            dissolverInternamente(
                    grupo,
                    "O grupo \"" + grupo.getNome() + "\" foi desfeito porque todos os demais membros saíram."
            );
        } else {
            notificacaoService.notificar(
                    grupo.getChefe(),
                    TipoNotificacao.MEMBRO_SAIU_GRUPO,
                    membro.getNome() + " saiu do grupo \"" + grupo.getNome() + "\".",
                    "/grupos/" + grupo.getId()
            );
        }
        return new MessageResponse("Você saiu do grupo com sucesso.");
    }

    @Transactional
    public MessageResponse dissolverGrupo(Long chefeId, Long grupoId) {
        GrupoAventureiros grupo = buscarGrupoAtivo(grupoId);
        exigirChefe(grupo, chefeId);

        if (grupo.isEhGrupoSolo()) {
            throw new BusinessRuleException("Não é possível dissolver o grupo solo padrão.");
        }

        dissolverInternamente(grupo, "O grupo \"" + grupo.getNome() + "\" foi dissolvido pelo Chefe.");
        return new MessageResponse("Grupo dissolvido com sucesso.");
    }

    public void dissolverInternamente(GrupoAventureiros grupo, String mensagemNotificacao) {
        List<ConviteGrupo> pendentes = conviteGrupoRepository.findAllByGrupoIdAndStatus(grupo.getId(), StatusConvite.PENDENTE);
        Instant agora = Instant.now();
        for (ConviteGrupo convite : pendentes) {
            convite.setStatus(StatusConvite.CANCELADO);
            convite.setRespondidoEm(agora);
        }

        List<Missao> missoesAbertas = missaoRepository
                .findAllByGruposQueAceitaramIdAndAtivaTrueAndFoiRealizadaFalse(grupo.getId());
        for (Missao missao : missoesAbertas) {
            missao.getGruposQueAceitaram().remove(grupo);
        }

        grupo.setAtivo(false);
        notificacaoService.notificarGrupo(
                grupo,
                TipoNotificacao.GRUPO_DISSOLVIDO,
                mensagemNotificacao,
                "/grupos",
                null
        );
    }

    public GrupoAventureiros buscarGrupoAtivo(Long grupoId) {
        return grupoRepository.findByIdAndAtivoTrue(grupoId)
                .orElseThrow(() -> new ResourceNotFoundException("Grupo não encontrado."));
    }

    public void exigirChefe(GrupoAventureiros grupo, Long usuarioId) {
        if (!Objects.equals(grupo.getChefe().getId(), usuarioId)) {
            throw new ForbiddenOperationException("Apenas o Chefe do Grupo pode executar esta ação.");
        }
    }

    private Aventureiro buscarAventureiroAtivo(Long id) {
        return aventureiroRepository.findByIdAndAtivoTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aventureiro não encontrado."));
    }

    private GrupoResponse mapearGrupoResponse(GrupoAventureiros grupo) {
        List<GrupoResponse.MembroGrupoItem> membros = grupo.getMembros().stream()
                .filter(Aventureiro::isAtivo)
                .sorted(Comparator.comparing((Aventureiro a) -> !Objects.equals(a.getId(), grupo.getChefe().getId()))
                        .thenComparing(Aventureiro::getNome, String.CASE_INSENSITIVE_ORDER))
                .map(m -> new GrupoResponse.MembroGrupoItem(
                        m.getId(),
                        m.getNome(),
                        m.getClasse(),
                        m.getFotoPerfilPath() != null ? "/usuarios/" + m.getId() + "/foto" : null,
                        Objects.equals(m.getId(), grupo.getChefe().getId())
                ))
                .toList();

        List<GrupoResponse.MissaoGrupoItem> missoes = grupo.getMissoesAceitasLista().stream()
                .filter(Missao::isAtiva)
                .sorted(Comparator.comparing(Missao::isFoiRealizada).thenComparing(Missao::getCreatedAt).reversed())
                .map(m -> new GrupoResponse.MissaoGrupoItem(
                        m.getId(),
                        m.getNome(),
                        m.getLocal(),
                        m.getStatusLabel(),
                        m.getGrupoQueConcluiu() != null && Objects.equals(m.getGrupoQueConcluiu().getId(), grupo.getId())
                ))
                .toList();

        return new GrupoResponse(
                grupo.getId(),
                grupo.getNome(),
                grupo.getDescricao(),
                montarFotoGrupoUrl(grupo),
                grupo.isEhGrupoSolo(),
                grupo.getChefe().getId(),
                grupo.getChefe().getNome(),
                grupo.getMissoesAceitas(),
                grupo.getMissoesBemSucedidas(),
                membros,
                missoes
        );
    }

    private String montarFotoGrupoUrl(GrupoAventureiros grupo) {
        return grupo.getFotoPerfilPath() != null ? "/grupos/" + grupo.getId() + "/foto" : null;
    }
}
