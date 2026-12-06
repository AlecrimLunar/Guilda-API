package br.com.avesderapina.guilda.repository.spec;

import br.com.avesderapina.guilda.domain.missao.Missao;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class MissaoSpecifications {

    private MissaoSpecifications() {}

    public static Specification<Missao> comFiltros(
            String termo,
            String local,
            String status,
            Boolean comRecompensa
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isTrue(root.get("ativa")));

            if (termo != null && !termo.isBlank()) {
                String pattern = "%" + termo.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("nome")), pattern),
                        cb.like(cb.lower(root.get("objetivo")), pattern)
                ));
            }

            if (local != null && !local.isBlank()) {
                String localPattern = "%" + local.trim().toLowerCase() + "%";
                predicates.add(cb.like(cb.lower(root.get("local")), localPattern));
            }

            if (status != null && !status.isBlank()) {
                switch (status.trim().toUpperCase()) {
                    case "ATIVA" -> {
                        predicates.add(cb.isFalse(root.get("foiRealizada")));
                        predicates.add(cb.isEmpty(root.get("gruposQueAceitaram")));
                    }
                    case "EM_ANDAMENTO" -> {
                        predicates.add(cb.isFalse(root.get("foiRealizada")));
                        predicates.add(cb.isNotEmpty(root.get("gruposQueAceitaram")));
                    }
                    case "CONCLUIDA_SUCESSO" -> {
                        predicates.add(cb.isTrue(root.get("foiRealizada")));
                        predicates.add(cb.isTrue(root.get("realizadaComSucesso")));
                    }
                    case "REALIZADA_SEM_SUCESSO" -> {
                        predicates.add(cb.isTrue(root.get("foiRealizada")));
                        predicates.add(cb.isFalse(root.get("realizadaComSucesso")));
                    }
                    default -> { }
                }
            }

            if (Boolean.TRUE.equals(comRecompensa)) {
                predicates.add(cb.isNotEmpty(root.get("recompensas")));
            } else if (Boolean.FALSE.equals(comRecompensa)) {
                predicates.add(cb.isEmpty(root.get("recompensas")));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
