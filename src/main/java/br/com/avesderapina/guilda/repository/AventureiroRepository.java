package br.com.avesderapina.guilda.repository;

import br.com.avesderapina.guilda.domain.usuario.Aventureiro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface AventureiroRepository extends JpaRepository<Aventureiro, Long>, JpaSpecificationExecutor<Aventureiro> {
    Optional<Aventureiro> findByIdAndAtivoTrue(Long id);
    List<Aventureiro> findAllByIdInAndAtivoTrue(Collection<Long> ids);
}
