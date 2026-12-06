package br.com.avesderapina.guilda.repository;

import br.com.avesderapina.guilda.domain.usuario.Solicitante;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SolicitanteRepository extends JpaRepository<Solicitante, Long> {
    Optional<Solicitante> findByIdAndAtivoTrue(Long id);
}
