package br.com.avesderapina.guilda.service;

import br.com.avesderapina.guilda.domain.grupo.GrupoAventureiros;
import br.com.avesderapina.guilda.domain.missao.*;
import br.com.avesderapina.guilda.domain.notificacao.TipoNotificacao;
import br.com.avesderapina.guilda.domain.usuario.Aventureiro;
import br.com.avesderapina.guilda.domain.usuario.Solicitante;
import br.com.avesderapina.guilda.dto.auth.MessageResponse;
import br.com.avesderapina.guilda.dto.grupo.ConviteGrupoResponse;
import br.com.avesderapina.guilda.dto.missao.*;
import br.com.avesderapina.guilda.dto.perfil.PerfilAventureiroResponse;
import br.com.avesderapina.guilda.exception.BusinessRuleException;
import br.com.avesderapina.guilda.exception.DuplicateResourceException;
import br.com.avesderapina.guilda.exception.ForbiddenOperationException;
import br.com.avesderapina.guilda.exception.ResourceNotFoundException;
import br.com.avesderapina.guilda.repository.*;
import br.com.avesderapina.guilda.repository.spec.MissaoSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
public class MissaoService {

    private final MissaoRepository missaoRepository;
    private final SolicitanteRepository solicitanteRepository;
    private final AventureiroRepository aventureiroRepository;
    private final GrupoRepository grupoRepository;
    private final SugestaoMissaoRepository sugestaoMissaoRepository;
    private final OfertaMissaoRepository ofertaMissaoRepository;
    private final ConviteGrupoService conviteGrupoService;
    private final NotificacaoService notificacaoService;

    public MissaoService(
            MissaoRepository missaoRepository,
            SolicitanteRepository solicitanteRepository,
            AventureiroRepository aventureiroRepository,
            GrupoRepository grupoRepository,
            SugestaoMissaoRepository sugestaoMissaoRepository,
            OfertaMissaoRepository ofertaMissaoRepository,
            ConviteGrupoService conviteGrupoService,
            NotificacaoService notificacaoService
    ) {
        this.missaoRepository = missaoRepository;
        this.solicitanteRepository = solicitanteRepository;
        this.aventureiroRepository = aventureiroRepository;
        this.grupoRepository = grupoRepository;
        this.sugestaoMissaoRepository = sugestaoMissaoRepository;
        this.ofertaMissaoRepository = ofertaMissaoRepository;
        this.conviteGrupoService = conviteGrupoService;
        this.notificacaoService = notificacaoService;
    }

    @Transactional
    public MissaoResponse criarMissao(Long solicitanteId, CriarMissaoRequest request) {
        Solicitante solicitante = solicitanteRepository.findByIdAndAtivoTrue(solicitanteId)
                .orElseThrow(() -> new ResourceNotFoundException("Solicitante não encontrado."));

        Missao missao = new Missao();
        missao.setNome(request.nome().trim());
        missao.setObjetivo(request.objetivo().trim());
        missao.setLocal(request.local().trim());
        missao.setSolicitante(solicitante);
        missao.definirRecompensas(request.recompensas());

        return mapearMissaoResponse(missaoRepository.save(missao));
    }

    @Transactional(readOnly = true)
    public Page<MissaoResponse> buscarComFiltros(
            String termo,
            String local,
            String status,
            Boolean comRecompensa,
            Pageable pageable
    ) {
        return missaoRepository
                .findAll(MissaoSpecifications.comFiltros(termo, local, status, comRecompensa), pageable)
                .map(this::mapearMissaoResponse);
    }

    @Transactional(readOnly = true)
    public MissaoResponse buscarPorId(Long missaoId, Long usuarioLogadoId) {
        Missao missao = buscarMissaoAtiva(missaoId);
        List<MissaoResponse.SugestaoRecebidaItem> sugestoes = usuarioLogadoId == null
                ? List.of()
                : sugestaoMissaoRepository.findAllByMissaoIdAndGrupoChefeIdOrderByCreatedAtDesc(missaoId, usuarioLogadoId)
                        .stream()
                        .map(s -> new MissaoResponse.SugestaoRecebidaItem(
                                s.getId(),
                                s.getGrupo().getId(),
                                s.getGrupo().getNome(),
                                s.getAventureiro().getId(),
                                s.getAventureiro().getNome(),
                                s.getAventureiro().getFotoPerfilPath() != null
                                        ? "/usuarios/" + s.getAventureiro().getId() + "/foto"
                                        : null,
                                s.getObservacao(),
                                s.getStatus(),
                                s.getCreatedAt()
                        ))
                        .toList();
        return mapearMissaoResponse(missao, sugestoes);
    }

    @Transactional(readOnly = true)
    public List<MissaoResponse> listarMissoesDoSolicitante(Long solicitanteId) {
        return missaoRepository
                .findAllBySolicitanteIdAndAtivaTrueOrderByFoiRealizadaAscCreatedAtDesc(solicitanteId)
                .stream()
                .map(this::mapearMissaoResponse)
                .toList();
    }

    @Transactional
    public MissaoResponse editarMissao(Long solicitanteId, Long missaoId, AtualizarMissaoRequest request) {
        Missao missao = buscarMissaoAtiva(missaoId);
        exigirDonoMissao(missao, solicitanteId);
        exigirMissaoNaoFinalizada(missao, "Missões já concluídas não podem ser editadas.");

        missao.setNome(request.nome().trim());
        missao.setObjetivo(request.objetivo().trim());
        missao.setLocal(request.local().trim());
        missao.definirRecompensas(request.recompensas());

        for (GrupoAventureiros grupo : missao.getGruposQueAceitaram()) {
            notificacaoService.notificarGrupo(
                    grupo,
                    TipoNotificacao.MISSAO_ATUALIZADA,
                    "A missão \"" + missao.getNome() + "\" foi atualizada pelo solicitante.",
                    "/missoes/" + missao.getId(),
                    null
            );
        }

        return mapearMissaoResponse(missao);
    }

    @Transactional
    public MessageResponse cancelarMissao(Long solicitanteId, Long missaoId) {
        Missao missao = buscarMissaoAtiva(missaoId);
        exigirDonoMissao(missao, solicitanteId);
        exigirMissaoNaoFinalizada(missao, "Missões já concluídas não podem ser canceladas.");

        missao.setAtiva(false);
        for (OfertaMissao oferta : ofertaMissaoRepository.findAllByMissaoIdAndStatus(missaoId, StatusOferta.PENDENTE)) {
            oferta.setStatus(StatusOferta.CANCELADA);
            oferta.setRespondidoEm(Instant.now());
        }

        for (GrupoAventureiros grupo : missao.getGruposQueAceitaram()) {
            notificacaoService.notificarGrupo(
                    grupo,
                    TipoNotificacao.MISSAO_CANCELADA,
                    "A missão \"" + missao.getNome() + "\" foi cancelada pelo solicitante.",
                    "/missoes",
                    null
            );
        }
        return new MessageResponse("Missão cancelada com sucesso.");
    }

    @Transactional
    public MissaoResponse aceitarMissao(Long aventureiroId, Long missaoId, AceitarMissaoRequest request) {
        Missao missao = buscarMissaoAtiva(missaoId);
        exigirMissaoNaoFinalizada(missao, "Esta missão já foi encerrada.");

        GrupoAventureiros grupo = resolverGrupoParaAceite(aventureiroId, request == null ? null : request.grupoId());
        if (!Objects.equals(grupo.getChefe().getId(), aventureiroId)) {
            throw new ForbiddenOperationException("Apenas o Chefe do Grupo pode aceitar formalmente uma missão.");
        }

        vincularGrupoAMissao(missao, grupo);
        return mapearMissaoResponse(missao);
    }

    @Transactional
    public MessageResponse desistirMissao(Long aventureiroId, Long missaoId, AceitarMissaoRequest request) {
        Missao missao = buscarMissaoAtiva(missaoId);
        exigirMissaoNaoFinalizada(missao, "Não é possível desistir de uma missão já concluída.");

        GrupoAventureiros grupo = resolverGrupoParaAceite(aventureiroId, request == null ? null : request.grupoId());
        if (!Objects.equals(grupo.getChefe().getId(), aventureiroId)) {
            throw new ForbiddenOperationException("Apenas o Chefe do Grupo pode desistir de uma missão.");
        }

        if (!missao.getGruposQueAceitaram().remove(grupo)) {
            throw new BusinessRuleException("Este grupo não está participando desta missão.");
        }

        notificacaoService.notificar(
                missao.getSolicitante(),
                TipoNotificacao.MISSAO_DESISTENCIA,
                "O grupo \"" + grupo.getNome() + "\" desistiu da missão \"" + missao.getNome() + "\".",
                "/missoes/" + missao.getId()
        );
        notificacaoService.notificarGrupo(
                grupo,
                TipoNotificacao.MISSAO_DESISTENCIA,
                "Seu grupo desistiu da missão \"" + missao.getNome() + "\".",
                "/missoes/" + missao.getId(),
                aventureiroId
        );
        return new MessageResponse("Participação na missão encerrada.");
    }

    @Transactional
    public MessageResponse sugerirMissao(Long aventureiroId, Long missaoId, SugerirMissaoRequest request) {
        Missao missao = buscarMissaoAtiva(missaoId);
        exigirMissaoNaoFinalizada(missao, "Não é possível sugerir uma missão já concluída.");

        Aventureiro aventureiro = aventureiroRepository.findByIdAndAtivoTrue(aventureiroId)
                .orElseThrow(() -> new ResourceNotFoundException("Aventureiro não encontrado."));
        GrupoAventureiros grupo = grupoRepository.findByIdAndAtivoTrue(request.grupoId())
                .orElseThrow(() -> new ResourceNotFoundException("Grupo não encontrado."));

        boolean ehMembro = grupo.getMembros().stream().anyMatch(m -> Objects.equals(m.getId(), aventureiroId));
        if (!ehMembro) {
            throw new ForbiddenOperationException("Você precisa ser membro do grupo para sugerir uma missão.");
        }
        if (Objects.equals(grupo.getChefe().getId(), aventureiroId)) {
            throw new BusinessRuleException("Como Chefe do Grupo, você pode aceitar a missão diretamente.");
        }
        if (missao.getGruposQueAceitaram().contains(grupo)) {
            throw new BusinessRuleException("Este grupo já aceitou esta missão.");
        }

        SugestaoMissao sugestao = new SugestaoMissao();
        sugestao.setMissao(missao);
        sugestao.setGrupo(grupo);
        sugestao.setAventureiro(aventureiro);
        sugestao.setObservacao(request.observacao() == null ? null : request.observacao().trim());
        sugestaoMissaoRepository.save(sugestao);

        notificacaoService.notificar(
                grupo.getChefe(),
                TipoNotificacao.MISSAO_SUGERIDA,
                aventureiro.getNome() + " sugeriu a missão \"" + missao.getNome() + "\" para o grupo \"" + grupo.getNome() + "\".",
                "/missoes/" + missao.getId()
        );

        return new MessageResponse("Sugestão enviada ao Chefe do grupo.");
    }

    @Transactional
    public MessageResponse ofertarMissao(Long solicitanteId, Long missaoId, OfertarMissaoRequest request) {
        Missao missao = buscarMissaoAtiva(missaoId);
        exigirDonoMissao(missao, solicitanteId);
        exigirMissaoNaoFinalizada(missao, "Não é possível ofertar uma missão já concluída.");

        Set<Long> grupoIds = new LinkedHashSet<>(request.grupoIds());
        for (Long grupoId : grupoIds) {
            GrupoAventureiros grupo = grupoRepository.findByIdAndAtivoTrue(grupoId)
                    .orElseThrow(() -> new ResourceNotFoundException("Grupo ID " + grupoId + " não encontrado."));

            if (missao.getGruposQueAceitaram().contains(grupo)) {
                throw new DuplicateResourceException("O grupo \"" + grupo.getNome() + "\" já aceitou esta missão.");
            }
            if (ofertaMissaoRepository.existsByMissaoIdAndGrupoIdAndStatus(missaoId, grupoId, StatusOferta.PENDENTE)) {
                throw new DuplicateResourceException("Já existe uma oferta pendente para o grupo \"" + grupo.getNome() + "\".");
            }

            OfertaMissao oferta = new OfertaMissao();
            oferta.setMissao(missao);
            oferta.setGrupo(grupo);
            oferta.setSolicitante(missao.getSolicitante());
            ofertaMissaoRepository.save(oferta);

            notificacaoService.notificar(
                    grupo.getChefe(),
                    TipoNotificacao.OFERTA_MISSAO_RECEBIDA,
                    missao.getSolicitante().getNome() + " ofertou a missão \"" + missao.getNome()
                            + "\" para o grupo \"" + grupo.getNome() + "\".",
                    "/missoes/" + missao.getId()
            );
        }
        return new MessageResponse("Oferta de missão enviada com sucesso.");
    }

    @Transactional
    public MissaoResponse aceitarOferta(Long chefeId, Long ofertaId) {
        OfertaMissao oferta = buscarOfertaPendenteParaChefe(chefeId, ofertaId);
        Missao missao = oferta.getMissao();
        if (!missao.isAtiva() || missao.isFoiRealizada()) {
            oferta.setStatus(StatusOferta.CANCELADA);
            oferta.setRespondidoEm(Instant.now());
            throw new BusinessRuleException("Esta missão já foi encerrada.");
        }

        oferta.setStatus(StatusOferta.ACEITA);
        oferta.setRespondidoEm(Instant.now());

        if (!missao.getGruposQueAceitaram().contains(oferta.getGrupo())) {
            vincularGrupoAMissao(missao, oferta.getGrupo());
        }
        notificacaoService.notificar(
                oferta.getSolicitante(),
                TipoNotificacao.OFERTA_MISSAO_ACEITA,
                "O grupo \"" + oferta.getGrupo().getNome() + "\" aceitou sua oferta para a missão \"" + missao.getNome() + "\".",
                "/missoes/" + missao.getId()
        );
        return mapearMissaoResponse(missao);
    }

    @Transactional
    public MessageResponse recusarOferta(Long chefeId, Long ofertaId) {
        OfertaMissao oferta = buscarOfertaPendenteParaChefe(chefeId, ofertaId);
        oferta.setStatus(StatusOferta.RECUSADA);
        oferta.setRespondidoEm(Instant.now());

        notificacaoService.notificar(
                oferta.getSolicitante(),
                TipoNotificacao.OFERTA_MISSAO_RECUSADA,
                "O grupo \"" + oferta.getGrupo().getNome() + "\" recusou a oferta para a missão \"" + oferta.getMissao().getNome() + "\".",
                "/missoes/" + oferta.getMissao().getId()
        );
        return new MessageResponse("Oferta recusada.");
    }

    @Transactional
    public MissaoResponse concluirMissao(Long solicitanteId, Long missaoId, ConcluirMissaoRequest request) {
        Missao missao = buscarMissaoAtiva(missaoId);
        exigirDonoMissao(missao, solicitanteId);
        exigirMissaoNaoFinalizada(missao, "Esta missão já foi concluída.");

        missao.setFoiRealizada(true);
        if (Boolean.TRUE.equals(request.realizadaComSucesso())) {
            if (request.grupoQueConcluiuId() == null) {
                throw new BusinessRuleException("Selecione o grupo que concluiu a missão com sucesso.");
            }
            GrupoAventureiros grupoVencedor = missao.getGruposQueAceitaram().stream()
                    .filter(g -> Objects.equals(g.getId(), request.grupoQueConcluiuId()))
                    .findFirst()
                    .orElseThrow(() -> new BusinessRuleException(
                            "O grupo selecionado deve estar entre os grupos que aceitaram esta missão."));

            missao.setRealizadaComSucesso(true);
            missao.setGrupoQueConcluiu(grupoVencedor);
            grupoVencedor.incrementarMissoesBemSucedidas();
            for (Aventureiro membro : grupoVencedor.getMembros()) {
                if (membro.isAtivo()) {
                    membro.incrementarMissoesBemSucedidas();
                }
            }
        } else {
            missao.setRealizadaComSucesso(false);
            missao.setGrupoQueConcluiu(null);
        }

        for (OfertaMissao oferta : ofertaMissaoRepository.findAllByMissaoIdAndStatus(missaoId, StatusOferta.PENDENTE)) {
            oferta.setStatus(StatusOferta.CANCELADA);
            oferta.setRespondidoEm(Instant.now());
        }

        String msgDesfecho = missao.isRealizadaComSucesso()
                ? "A missão \"" + missao.getNome() + "\" foi concluída com sucesso pelo grupo \""
                        + missao.getGrupoQueConcluiu().getNome() + "\"."
                : "A missão \"" + missao.getNome() + "\" foi encerrada sem sucesso.";

        for (GrupoAventureiros grupo : missao.getGruposQueAceitaram()) {
            notificacaoService.notificarGrupo(
                    grupo,
                    TipoNotificacao.MISSAO_CONCLUIDA,
                    msgDesfecho,
                    "/missoes/" + missao.getId(),
                    null
            );
        }

        return mapearMissaoResponse(missao);
    }

    @Transactional(readOnly = true)
    public PainelAventureiroResponse carregarPainelAventureiro(Long aventureiroId) {
        List<GrupoAventureiros> grupos = grupoRepository
                .findAllByMembrosIdAndAtivoTrueOrderByEhGrupoSoloDescNomeAsc(aventureiroId);

        List<PerfilAventureiroResponse.GrupoResumoItem> gruposResumo = grupos.stream()
                .map(g -> new PerfilAventureiroResponse.GrupoResumoItem(
                        g.getId(),
                        g.getNome(),
                        g.getFotoPerfilPath() != null ? "/grupos/" + g.getId() + "/foto" : null,
                        g.isEhGrupoSolo(),
                        Objects.equals(g.getChefe().getId(), aventureiroId)
                ))
                .toList();

        List<Long> todosGrupoIds = grupos.stream().map(GrupoAventureiros::getId).toList();
        List<MissaoResponse> missoesDosGrupos = todosGrupoIds.isEmpty()
                ? List.of()
                : missaoRepository.findDistinctByGruposQueAceitaramIdInAndAtivaTrueOrderByFoiRealizadaAscCreatedAtDesc(todosGrupoIds)
                        .stream()
                        .map(this::mapearMissaoResponse)
                        .toList();

        List<ConviteGrupoResponse> convites = conviteGrupoService.listarPendentes(aventureiroId);

        List<Long> gruposChefiadosIds = grupos.stream()
                .filter(g -> Objects.equals(g.getChefe().getId(), aventureiroId))
                .map(GrupoAventureiros::getId)
                .toList();

        List<PainelAventureiroResponse.SugestaoItem> sugestoes = gruposChefiadosIds.isEmpty()
                ? List.of()
                : sugestaoMissaoRepository.findAllByGrupoIdInAndStatusOrderByCreatedAtDesc(gruposChefiadosIds, StatusSugestao.PENDENTE)
                        .stream()
                        .map(s -> new PainelAventureiroResponse.SugestaoItem(
                                s.getId(),
                                s.getMissao().getId(),
                                s.getMissao().getNome(),
                                s.getGrupo().getId(),
                                s.getGrupo().getNome(),
                                s.getAventureiro().getId(),
                                s.getAventureiro().getNome(),
                                s.getObservacao(),
                                s.getStatus(),
                                s.getCreatedAt()
                        ))
                        .toList();

        List<PainelAventureiroResponse.OfertaItem> ofertas = gruposChefiadosIds.isEmpty()
                ? List.of()
                : ofertaMissaoRepository.findAllByGrupoIdInAndStatusOrderByCreatedAtDesc(gruposChefiadosIds, StatusOferta.PENDENTE)
                        .stream()
                        .map(o -> new PainelAventureiroResponse.OfertaItem(
                                o.getId(),
                                o.getMissao().getId(),
                                o.getMissao().getNome(),
                                o.getGrupo().getId(),
                                o.getGrupo().getNome(),
                                o.getSolicitante().getId(),
                                o.getSolicitante().getNome(),
                                o.getStatus(),
                                o.getCreatedAt()
                        ))
                        .toList();

        return new PainelAventureiroResponse(gruposResumo, missoesDosGrupos, convites, sugestoes, ofertas);
    }

    private void vincularGrupoAMissao(Missao missao, GrupoAventureiros grupo) {
        if (!missao.getGruposQueAceitaram().add(grupo)) {
            throw new DuplicateResourceException("Este grupo já aceitou esta missão.");
        }
        grupo.incrementarMissoesAceitas();
        for (Aventureiro membro : grupo.getMembros()) {
            if (membro.isAtivo()) {
                membro.incrementarMissoesAceitas();
            }
        }
        notificacaoService.notificar(
                missao.getSolicitante(),
                TipoNotificacao.MISSAO_ACEITA,
                "O grupo \"" + grupo.getNome() + "\" aceitou sua missão \"" + missao.getNome() + "\".",
                "/missoes/" + missao.getId()
        );
        notificacaoService.notificarGrupo(
                grupo,
                TipoNotificacao.MISSAO_ACEITA,
                "Seu grupo aceitou a missão \"" + missao.getNome() + "\".",
                "/missoes/" + missao.getId(),
                grupo.getChefe().getId()
        );
    }

    private GrupoAventureiros resolverGrupoParaAceite(Long aventureiroId, Long grupoId) {
        if (grupoId == null) {
            return grupoRepository.findByChefeIdAndEhGrupoSoloTrueAndAtivoTrue(aventureiroId)
                    .orElseThrow(() -> new ResourceNotFoundException("Grupo solo do aventureiro não encontrado."));
        }
        return grupoRepository.findByIdAndAtivoTrue(grupoId)
                .orElseThrow(() -> new ResourceNotFoundException("Grupo não encontrado."));
    }

    private OfertaMissao buscarOfertaPendenteParaChefe(Long chefeId, Long ofertaId) {
        OfertaMissao oferta = ofertaMissaoRepository.findById(ofertaId)
                .orElseThrow(() -> new ResourceNotFoundException("Oferta de missão não encontrada."));
        if (!Objects.equals(oferta.getGrupo().getChefe().getId(), chefeId)) {
            throw new ForbiddenOperationException("Apenas o Chefe do grupo ofertado pode responder esta oferta.");
        }
        if (oferta.getStatus() != StatusOferta.PENDENTE) {
            throw new BusinessRuleException("Esta oferta já foi respondida ou cancelada.");
        }
        return oferta;
    }

    private Missao buscarMissaoAtiva(Long missaoId) {
        return missaoRepository.findByIdAndAtivaTrue(missaoId)
                .orElseThrow(() -> new ResourceNotFoundException("Missão não encontrada."));
    }

    private void exigirDonoMissao(Missao missao, Long solicitanteId) {
        if (!Objects.equals(missao.getSolicitante().getId(), solicitanteId)) {
            throw new ForbiddenOperationException("Apenas o solicitante autor pode gerenciar esta missão.");
        }
    }

    private void exigirMissaoNaoFinalizada(Missao missao, String mensagem) {
        if (missao.isFoiRealizada()) {
            throw new BusinessRuleException(mensagem);
        }
    }

    private MissaoResponse mapearMissaoResponse(Missao m) {
        return mapearMissaoResponse(m, List.of());
    }

    private MissaoResponse mapearMissaoResponse(Missao m, List<MissaoResponse.SugestaoRecebidaItem> sugestoesRecebidas) {
        List<MissaoResponse.GrupoParticipanteItem> grupos = m.getGruposQueAceitaram().stream()
                .filter(GrupoAventureiros::isAtivo)
                .map(g -> new MissaoResponse.GrupoParticipanteItem(
                        g.getId(),
                        g.getNome(),
                        g.getFotoPerfilPath() != null ? "/grupos/" + g.getId() + "/foto" : null,
                        g.isEhGrupoSolo()
                ))
                .toList();

        Solicitante solicitante = m.getSolicitante();
        String solicitanteFotoUrl = solicitante.getFotoPerfilPath() != null
                ? "/usuarios/" + solicitante.getId() + "/foto"
                : null;

        return new MissaoResponse(
                m.getId(),
                m.getNome(),
                m.getObjetivo(),
                m.getLocal(),
                m.getRecompensas().stream().map(Recompensa::getDescricao).toList(),
                solicitante.getId(),
                solicitante.getNome(),
                solicitante.getCidade(),
                solicitanteFotoUrl,
                m.isFoiRealizada(),
                m.isRealizadaComSucesso(),
                m.getStatusLabel(),
                m.getGrupoQueConcluiu() != null ? m.getGrupoQueConcluiu().getId() : null,
                m.getGrupoQueConcluiu() != null ? m.getGrupoQueConcluiu().getNome() : null,
                grupos,
                sugestoesRecebidas,
                m.getCreatedAt()
        );
    }
}
