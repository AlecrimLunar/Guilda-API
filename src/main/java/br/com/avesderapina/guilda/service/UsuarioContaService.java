package br.com.avesderapina.guilda.service;

import br.com.avesderapina.guilda.domain.grupo.ConviteGrupo;
import br.com.avesderapina.guilda.domain.grupo.GrupoAventureiros;
import br.com.avesderapina.guilda.domain.grupo.StatusConvite;
import br.com.avesderapina.guilda.domain.missao.Missao;
import br.com.avesderapina.guilda.domain.missao.OfertaMissao;
import br.com.avesderapina.guilda.domain.missao.StatusOferta;
import br.com.avesderapina.guilda.domain.notificacao.TipoNotificacao;
import br.com.avesderapina.guilda.domain.usuario.Aventureiro;
import br.com.avesderapina.guilda.domain.usuario.Solicitante;
import br.com.avesderapina.guilda.domain.usuario.Usuario;
import br.com.avesderapina.guilda.dto.auth.AlterarSenhaRequest;
import br.com.avesderapina.guilda.dto.auth.ExcluirContaRequest;
import br.com.avesderapina.guilda.dto.auth.MessageResponse;
import br.com.avesderapina.guilda.exception.BusinessRuleException;
import br.com.avesderapina.guilda.exception.ResourceNotFoundException;
import br.com.avesderapina.guilda.repository.ConviteGrupoRepository;
import br.com.avesderapina.guilda.repository.GrupoRepository;
import br.com.avesderapina.guilda.repository.MissaoRepository;
import br.com.avesderapina.guilda.repository.OfertaMissaoRepository;
import br.com.avesderapina.guilda.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
public class UsuarioContaService {

    private final UsuarioRepository usuarioRepository;
    private final GrupoRepository grupoRepository;
    private final ConviteGrupoRepository conviteGrupoRepository;
    private final MissaoRepository missaoRepository;
    private final OfertaMissaoRepository ofertaMissaoRepository;
    private final NotificacaoService notificacaoService;
    private final PasswordEncoder passwordEncoder;

    public UsuarioContaService(
            UsuarioRepository usuarioRepository,
            GrupoRepository grupoRepository,
            ConviteGrupoRepository conviteGrupoRepository,
            MissaoRepository missaoRepository,
            OfertaMissaoRepository ofertaMissaoRepository,
            NotificacaoService notificacaoService,
            PasswordEncoder passwordEncoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.grupoRepository = grupoRepository;
        this.conviteGrupoRepository = conviteGrupoRepository;
        this.missaoRepository = missaoRepository;
        this.ofertaMissaoRepository = ofertaMissaoRepository;
        this.notificacaoService = notificacaoService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public MessageResponse alterarSenha(Long usuarioId, AlterarSenhaRequest request) {
        Usuario usuario = usuarioRepository.findByIdAndAtivoTrue(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado."));

        if (!passwordEncoder.matches(request.senhaAtual(), usuario.getSenhaHash())) {
            throw new BusinessRuleException("A senha atual informada está incorreta.");
        }
        if (!request.novaSenha().equals(request.confirmarNovaSenha())) {
            throw new BusinessRuleException("A nova senha e a confirmação não coincidem.");
        }

        usuario.setSenhaHash(passwordEncoder.encode(request.novaSenha()));
        usuario.incrementarTokenVersion();
        return new MessageResponse("Sua senha foi alterada com segurança");
    }

    @Transactional
    public MessageResponse excluirConta(Long usuarioId, ExcluirContaRequest request) {
        Usuario usuario = usuarioRepository.findByIdAndAtivoTrue(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado."));

        if (!passwordEncoder.matches(request.senhaAtual(), usuario.getSenhaHash())) {
            throw new BusinessRuleException("Senha incorreta. Não foi possível excluir a conta.");
        }

        if (usuario instanceof Solicitante solicitante) {
            tratarExclusaoSolicitante(solicitante);
        } else if (usuario instanceof Aventureiro aventureiro) {
            tratarExclusaoAventureiro(aventureiro);
        }

        usuario.setAtivo(false);
        usuario.setEmail("deleted_" + usuario.getId() + "_" + usuario.getEmail());
        usuario.incrementarTokenVersion();
        return new MessageResponse("Conta excluída com sucesso.");
    }

    private void tratarExclusaoSolicitante(Solicitante solicitante) {
        List<Missao> missoesAbertas = missaoRepository.findAllBySolicitanteIdAndAtivaTrueAndFoiRealizadaFalse(solicitante.getId());
        for (Missao missao : missoesAbertas) {
            missao.setAtiva(false);
            for (OfertaMissao oferta : ofertaMissaoRepository.findAllByMissaoIdAndStatus(missao.getId(), StatusOferta.PENDENTE)) {
                oferta.setStatus(StatusOferta.CANCELADA);
                oferta.setRespondidoEm(Instant.now());
            }
            for (GrupoAventureiros grupo : missao.getGruposQueAceitaram()) {
                notificacaoService.notificarGrupo(
                        grupo,
                        TipoNotificacao.MISSAO_CANCELADA,
                        "A missão \"" + missao.getNome() + "\" foi cancelada porque o solicitante encerrou a conta.",
                        "/missoes",
                        null
                );
            }
        }
    }

    private void tratarExclusaoAventureiro(Aventureiro aventureiro) {
        List<GrupoAventureiros> grupos = grupoRepository.findAllByMembrosIdAndAtivoTrueOrderByEhGrupoSoloDescNomeAsc(aventureiro.getId());
        for (GrupoAventureiros grupo : grupos) {
            if (grupo.isEhGrupoSolo()) {
                grupo.setAtivo(false);
                continue;
            }

            grupo.removerMembro(aventureiro);
            if (Objects.equals(grupo.getChefe().getId(), aventureiro.getId())) {
                Aventureiro proximoChefe = grupo.getMembros().stream()
                        .filter(Usuario::isAtivo)
                        .min(Comparator.comparing(Usuario::getId))
                        .orElse(null);

                if (proximoChefe != null) {
                    grupo.setChefe(proximoChefe);
                    notificacaoService.notificarGrupo(
                            grupo,
                            TipoNotificacao.LIDERANCA_TRANSFERIDA,
                            "A liderança do grupo \"" + grupo.getNome() + "\" foi transferida para " + proximoChefe.getNome() + ".",
                            "/grupos/" + grupo.getId(),
                            null
                    );
                } else {
                    long pendentes = conviteGrupoRepository.countByGrupoIdAndStatus(grupo.getId(), StatusConvite.PENDENTE);
                    if (pendentes == 0) {
                        grupo.setAtivo(false);
                    }
                }
            } else {
                long pendentes = conviteGrupoRepository.countByGrupoIdAndStatus(grupo.getId(), StatusConvite.PENDENTE);
                if (grupo.getMembros().size() <= 1 && pendentes == 0) {
                    grupo.setAtivo(false);
                    notificacaoService.notificar(
                            grupo.getChefe(),
                            TipoNotificacao.GRUPO_DISSOLVIDO,
                            "O grupo \"" + grupo.getNome() + "\" foi desfeito por falta de membros.",
                            "/grupos"
                    );
                } else {
                    notificacaoService.notificar(
                            grupo.getChefe(),
                            TipoNotificacao.MEMBRO_SAIU_GRUPO,
                            aventureiro.getNome() + " saiu do grupo \"" + grupo.getNome() + "\".",
                            "/grupos/" + grupo.getId()
                    );
                }
            }
        }

        List<ConviteGrupo> convitesPendentes = conviteGrupoRepository
                .findAllByAventureiroConvidadoIdAndStatusAndExpiraEmAfterOrderByEnviadoEmDesc(
                        aventureiro.getId(), StatusConvite.PENDENTE, Instant.now());
        for (ConviteGrupo convite : convitesPendentes) {
            convite.setStatus(StatusConvite.CANCELADO);
            convite.setRespondidoEm(Instant.now());
        }
    }
}
