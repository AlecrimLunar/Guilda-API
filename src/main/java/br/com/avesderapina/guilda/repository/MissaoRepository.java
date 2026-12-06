package br.com.avesderapina.guilda.repository;

import br.com.avesderapina.guilda.domain.missao.Missao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface MissaoRepository extends JpaRepository<Missao, Long>, JpaSpecificationExecutor<Missao> {
    Optional<Missao> findByIdAndAtivaTrue(Long id);
    List<Missao> findAllBySolicitanteIdAndAtivaTrueOrderByFoiRealizadaAscCreatedAtDesc(Long solicitanteId);
    long countBySolicitanteIdAndAtivaTrue(Long solicitanteId);
    List<Missao> findAllBySolicitanteIdAndAtivaTrueAndFoiRealizadaFalse(Long solicitanteId);
    List<Missao> findAllByGruposQueAceitaramIdAndAtivaTrueAndFoiRealizadaFalse(Long grupoId);
    List<Missao> findDistinctByGruposQueAceitaramIdInAndAtivaTrueOrderByFoiRealizadaAscCreatedAtDesc(List<Long> grupoIds);
}
