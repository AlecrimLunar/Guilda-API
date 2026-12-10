package br.com.avesderapina.guilda.repository.spec;

import br.com.avesderapina.guilda.domain.grupo.GrupoAventureiros;
import br.com.avesderapina.guilda.domain.usuario.Aventureiro;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class GrupoSpecifications {

    private GrupoSpecifications() {}

    public static Specification<GrupoAventureiros> comFiltros(
            String nome,
            String classe,
            Integer minMissoesConcluidas,
            Boolean incluirSolo
    ) {
        return (root, query, cb) -> {
            if (query != null) {
                query.distinct(true);
            }
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isTrue(root.get("ativo")));

            if (!Boolean.TRUE.equals(incluirSolo)) {
                predicates.add(cb.isFalse(root.get("ehGrupoSolo")));
            }

            if (nome != null && !nome.isBlank()) {
                String trimmed = nome.trim();
                Predicate porNome = cb.like(cb.lower(root.get("nome")), "%" + trimmed.toLowerCase() + "%");
                Long numericId = AventureiroSpecifications.parseIdIfNumeric(trimmed);
                if (numericId != null) {
                    predicates.add(cb.or(cb.equal(root.get("id"), numericId), porNome));
                } else {
                    predicates.add(porNome);
                }
            }

            if (classe != null && !classe.isBlank()) {
                Join<GrupoAventureiros, Aventureiro> membrosJoin = root.join("membros");
                predicates.add(cb.equal(cb.lower(membrosJoin.get("classe")), classe.trim().toLowerCase()));
            }

            if (minMissoesConcluidas != null && minMissoesConcluidas > 0) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("missoesBemSucedidas"), minMissoesConcluidas));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
