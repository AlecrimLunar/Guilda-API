package br.com.avesderapina.guilda.repository;

import br.com.avesderapina.guilda.domain.grupo.ConviteGrupo;
import br.com.avesderapina.guilda.domain.grupo.StatusConvite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface ConviteGrupoRepository extends JpaRepository<ConviteGrupo, Long> {
    List<ConviteGrupo> findAllByGrupoIdAndStatus(Long grupoId, StatusConvite status);
    List<ConviteGrupo> findAllByAventureiroConvidadoIdAndStatusAndExpiraEmAfterOrderByEnviadoEmDesc(
            Long aventureiroId, StatusConvite status, Instant agora);
    boolean existsByGrupoIdAndAventureiroConvidadoIdAndStatus(Long grupoId, Long aventureiroId, StatusConvite status);
    long countByGrupoIdAndStatus(Long grupoId, StatusConvite status);
    List<ConviteGrupo> findAllByStatusAndExpiraEmLessThanEqual(StatusConvite status, Instant limite);
}
