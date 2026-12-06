package br.com.avesderapina.guilda.repository;

import br.com.avesderapina.guilda.domain.missao.OfertaMissao;
import br.com.avesderapina.guilda.domain.missao.StatusOferta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OfertaMissaoRepository extends JpaRepository<OfertaMissao, Long> {
    boolean existsByMissaoIdAndGrupoIdAndStatus(Long missaoId, Long grupoId, StatusOferta status);
    List<OfertaMissao> findAllByGrupoIdInAndStatusOrderByCreatedAtDesc(List<Long> grupoIds, StatusOferta status);
    List<OfertaMissao> findAllByMissaoIdAndStatus(Long missaoId, StatusOferta status);
}
