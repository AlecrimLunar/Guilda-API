package br.com.avesderapina.guilda.service;

import br.com.avesderapina.guilda.domain.grupo.ConviteGrupo;
import br.com.avesderapina.guilda.domain.grupo.GrupoAventureiros;
import br.com.avesderapina.guilda.domain.grupo.StatusConvite;
import br.com.avesderapina.guilda.domain.notificacao.TipoNotificacao;
import br.com.avesderapina.guilda.dto.auth.MessageResponse;
import br.com.avesderapina.guilda.dto.grupo.ConviteGrupoResponse;
import br.com.avesderapina.guilda.exception.BusinessRuleException;
import br.com.avesderapina.guilda.exception.ForbiddenOperationException;
import br.com.avesderapina.guilda.exception.ResourceNotFoundException;
import br.com.avesderapina.guilda.repository.ConviteGrupoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
public class ConviteGrupoService {

    private final ConviteGrupoRepository conviteGrupoRepository;
    private final GrupoService grupoService;
    private final NotificacaoService notificacaoService;

    public ConviteGrupoService(
            ConviteGrupoRepository conviteGrupoRepository,
            GrupoService grupoService,
            NotificacaoService notificacaoService
    ) {
        this.conviteGrupoRepository = conviteGrupoRepository;
        this.grupoService = grupoService;
        this.notificacaoService = notificacaoService;
    }

    @Transactional(readOnly = true)
    public List<ConviteGrupoResponse> listarPendentes(Long aventureiroId) {
        return conviteGrupoRepository
                .findAllByAventureiroConvidadoIdAndStatusAndExpiraEmAfterOrderByEnviadoEmDesc(
                        aventureiroId, StatusConvite.PENDENTE, Instant.now())
                .stream()
                .filter(c -> c.getGrupo().isAtivo())
                .map(this::mapearConvite)
                .toList();
    }

    @Transactional
    public MessageResponse aceitarConvite(Long aventureiroId, Long conviteId) {
        ConviteGrupo convite = buscarConviteDoUsuario(aventureiroId, conviteId);
        Instant agora = Instant.now();

        if (convite.isExpirado(agora)) {
            tratarExpiracaoUnica(convite, agora);
            throw new BusinessRuleException("Este convite expirou.");
        }

        GrupoAventureiros grupo = convite.getGrupo();
        if (!grupo.isAtivo()) {
            throw new BusinessRuleException("Este grupo não está mais ativo.");
        }

        convite.setStatus(StatusConvite.ACEITO);
        convite.setRespondidoEm(agora);
        grupo.adicionarMembro(convite.getAventureiroConvidado());

        notificacaoService.notificar(
                grupo.getChefe(),
                TipoNotificacao.CONVITE_GRUPO_ACEITO,
                convite.getAventureiroConvidado().getNome() + " aceitou o convite para o grupo \"" + grupo.getNome() + "\".",
                "/grupos/" + grupo.getId()
        );

        return new MessageResponse("Você entrou no grupo \"" + grupo.getNome() + "\"!");
    }

    @Transactional
    public MessageResponse recusarConvite(Long aventureiroId, Long conviteId) {
        ConviteGrupo convite = buscarConviteDoUsuario(aventureiroId, conviteId);
        Instant agora = Instant.now();

        convite.setStatus(StatusConvite.RECUSADO);
        convite.setRespondidoEm(agora);

        GrupoAventureiros grupo = convite.getGrupo();
        notificacaoService.notificar(
                grupo.getChefe(),
                TipoNotificacao.CONVITE_GRUPO_RECUSADO,
                convite.getAventureiroConvidado().getNome() + " recusou o convite para o grupo \"" + grupo.getNome() + "\".",
                "/grupos/" + grupo.getId()
        );

        verificarDissolucaoPorFaltaDeMembros(grupo);
        return new MessageResponse("Convite recusado.");
    }

    @Transactional
    public int expirarConvitesVencidos(Instant agora) {
        List<ConviteGrupo> vencidos = conviteGrupoRepository.findAllByStatusAndExpiraEmLessThanEqual(
                StatusConvite.PENDENTE, agora);
        if (vencidos.isEmpty()) {
            return 0;
        }

        Set<GrupoAventureiros> gruposAfetados = new LinkedHashSet<>();
        for (ConviteGrupo convite : vencidos) {
            convite.setStatus(StatusConvite.EXPIRADO);
            convite.setRespondidoEm(agora);
            gruposAfetados.add(convite.getGrupo());
        }

        for (GrupoAventureiros grupo : gruposAfetados) {
            if (grupo.isAtivo()) {
                verificarDissolucaoPorFaltaDeMembros(grupo);
            }
        }
        return vencidos.size();
    }

    private void tratarExpiracaoUnica(ConviteGrupo convite, Instant agora) {
        convite.setStatus(StatusConvite.EXPIRADO);
        convite.setRespondidoEm(agora);
        verificarDissolucaoPorFaltaDeMembros(convite.getGrupo());
    }

    private void verificarDissolucaoPorFaltaDeMembros(GrupoAventureiros grupo) {
        if (!grupo.isAtivo() || grupo.isEhGrupoSolo()) {
            return;
        }
        long pendentes = conviteGrupoRepository.countByGrupoIdAndStatus(grupo.getId(), StatusConvite.PENDENTE);
        if (grupo.getMembros().size() <= 1 && pendentes == 0) {
            grupoService.dissolverInternamente(
                    grupo,
                    "Infelizmente, todos recusaram seu convite e o grupo foi desfeito."
            );
        }
    }

    private ConviteGrupo buscarConviteDoUsuario(Long aventureiroId, Long conviteId) {
        ConviteGrupo convite = conviteGrupoRepository.findById(conviteId)
                .orElseThrow(() -> new ResourceNotFoundException("Convite não encontrado."));
        if (!Objects.equals(convite.getAventureiroConvidado().getId(), aventureiroId)) {
            throw new ForbiddenOperationException("Você não tem permissão para responder a este convite.");
        }
        if (convite.getStatus() != StatusConvite.PENDENTE) {
            throw new BusinessRuleException("Este convite já foi respondido ou encerrado.");
        }
        return convite;
    }

    public ConviteGrupoResponse mapearConvite(ConviteGrupo c) {
        return new ConviteGrupoResponse(
                c.getId(),
                c.getGrupo().getId(),
                c.getGrupo().getNome(),
                c.getGrupo().getChefe().getId(),
                c.getGrupo().getChefe().getNome(),
                c.getAventureiroConvidado().getId(),
                c.getAventureiroConvidado().getNome(),
                c.getStatus(),
                c.getEnviadoEm(),
                c.getExpiraEm()
        );
    }
}
