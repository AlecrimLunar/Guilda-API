package br.com.avesderapina.guilda.repository.spec;

import br.com.avesderapina.guilda.domain.usuario.Aventureiro;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class AventureiroSpecifications {

    private AventureiroSpecifications() {}

    public static Specification<Aventureiro> comTermo(String termo) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isTrue(root.get("ativo")));

            if (termo != null && !termo.isBlank()) {
                String trimmed = termo.trim();
                String pattern = "%" + trimmed.toLowerCase() + "%";
                Predicate porNomeOuClasse = cb.or(
                        cb.like(cb.lower(root.get("nome")), pattern),
                        cb.like(cb.lower(root.get("classe")), pattern)
                );

                Long numericId = parseIdIfNumeric(trimmed);
                if (numericId != null) {
                    predicates.add(cb.or(cb.equal(root.get("id"), numericId), porNomeOuClasse));
                } else {
                    predicates.add(porNomeOuClasse);
                }
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    static Long parseIdIfNumeric(String value) {
        String normalized = value.startsWith("#") ? value.substring(1).trim() : value;
        if (normalized.isEmpty() || !normalized.chars().allMatch(Character::isDigit)) {
            return null;
        }
        try {
            return Long.parseLong(normalized);
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
