package br.com.avesderapina.guilda.repository;

import br.com.avesderapina.guilda.domain.missao.StatusSugestao;
import br.com.avesderapina.guilda.domain.missao.SugestaoMissao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SugestaoMissaoRepository extends JpaRepository<SugestaoMissao, Long> {
    List<SugestaoMissao> findAllByGrupoIdInAndStatusOrderByCreatedAtDesc(List<Long> grupoIds, StatusSugestao status);
    List<SugestaoMissao> findAllByGrupoIdOrderByCreatedAtDesc(Long grupoId);
    List<SugestaoMissao> findAllByMissaoIdAndGrupoChefeIdOrderByCreatedAtDesc(Long missaoId, Long chefeId);
}
