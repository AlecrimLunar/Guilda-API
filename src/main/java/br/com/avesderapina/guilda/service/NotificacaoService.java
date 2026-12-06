package br.com.avesderapina.guilda.service;

import br.com.avesderapina.guilda.domain.grupo.GrupoAventureiros;
import br.com.avesderapina.guilda.domain.notificacao.Notificacao;
import br.com.avesderapina.guilda.domain.notificacao.TipoNotificacao;
import br.com.avesderapina.guilda.domain.usuario.Aventureiro;
import br.com.avesderapina.guilda.domain.usuario.Usuario;
import br.com.avesderapina.guilda.dto.notificacao.NotificacaoResponse;
import br.com.avesderapina.guilda.exception.ResourceNotFoundException;
import br.com.avesderapina.guilda.repository.NotificacaoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
public class NotificacaoService {

    private final NotificacaoRepository notificacaoRepository;

    public NotificacaoService(NotificacaoRepository notificacaoRepository) {
        this.notificacaoRepository = notificacaoRepository;
    }

    @Transactional
    public void notificar(Usuario usuario, TipoNotificacao tipo, String mensagem, String linkReferencia) {
        if (usuario == null || !usuario.isAtivo()) {
            return;
        }
        Notificacao notificacao = new Notificacao();
        notificacao.setUsuario(usuario);
        notificacao.setTipo(tipo);
        notificacao.setMensagem(mensagem);
        notificacao.setLinkReferencia(linkReferencia);
        notificacaoRepository.save(notificacao);
    }

    @Transactional
    public void notificarGrupo(
            GrupoAventureiros grupo,
            TipoNotificacao tipo,
            String mensagem,
            String linkReferencia,
            Long excluirUsuarioId
    ) {
        for (Aventureiro membro : grupo.getMembros()) {
            if (!Objects.equals(membro.getId(), excluirUsuarioId)) {
                notificar(membro, tipo, mensagem, linkReferencia);
            }
        }
    }

    @Transactional(readOnly = true)
    public NotificacaoResponse.NotificacoesPageResponse listar(Long usuarioId, Pageable pageable) {
        Page<Notificacao> page = notificacaoRepository.findAllByUsuarioIdOrderByCreatedAtDesc(usuarioId, pageable);
        long naoLidas = notificacaoRepository.countByUsuarioIdAndLidaFalse(usuarioId);
        List<NotificacaoResponse> content = page.getContent().stream()
                .map(n -> new NotificacaoResponse(
                        n.getId(),
                        n.getTipo(),
                        n.getMensagem(),
                        n.getLinkReferencia(),
                        n.isLida(),
                        n.getCreatedAt()
                ))
                .toList();
        return new NotificacaoResponse.NotificacoesPageResponse(
                naoLidas,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                content
        );
    }

    @Transactional
    public NotificacaoResponse marcarComoLida(Long usuarioId, Long notificacaoId) {
        Notificacao notificacao = notificacaoRepository.findByIdAndUsuarioId(notificacaoId, usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Notificação não encontrada."));
        notificacao.setLida(true);
        return new NotificacaoResponse(
                notificacao.getId(),
                notificacao.getTipo(),
                notificacao.getMensagem(),
                notificacao.getLinkReferencia(),
                notificacao.isLida(),
                notificacao.getCreatedAt()
        );
    }

    @Transactional
    public int marcarTodasComoLidas(Long usuarioId) {
        return notificacaoRepository.marcarTodasComoLidas(usuarioId);
    }
}
