package br.com.avesderapina.guilda.repository;

import br.com.avesderapina.guilda.domain.grupo.GrupoAventureiros;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface GrupoRepository extends JpaRepository<GrupoAventureiros, Long>, JpaSpecificationExecutor<GrupoAventureiros> {

    Optional<GrupoAventureiros> findByIdAndAtivoTrue(Long id);

    Optional<GrupoAventureiros> findByChefeIdAndEhGrupoSoloTrueAndAtivoTrue(Long chefeId);

    List<GrupoAventureiros> findAllByMembrosIdAndAtivoTrueOrderByEhGrupoSoloDescNomeAsc(Long aventureiroId);

    List<GrupoAventureiros> findAllByChefeIdAndAtivoTrueOrderByEhGrupoSoloDescNomeAsc(Long chefeId);

    @Query("""
            SELECT g FROM GrupoAventureiros g
            WHERE g.ativo = true
            ORDER BY g.missoesBemSucedidas DESC,
                     CASE WHEN g.missoesAceitas = 0 THEN 0.0
                          ELSE (g.missoesBemSucedidas * 1.0 / g.missoesAceitas) END DESC,
                     g.missoesAceitas ASC,
                     LOWER(g.nome) ASC
            """)
    Page<GrupoAventureiros> findRankingGeral(Pageable pageable);
}
