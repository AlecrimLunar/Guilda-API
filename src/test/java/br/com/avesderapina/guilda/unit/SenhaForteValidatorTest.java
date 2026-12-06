package br.com.avesderapina.guilda.unit;

import br.com.avesderapina.guilda.validation.SenhaForteValidator;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SenhaForteValidatorTest {

    @Test
    void deveAceitarSenhaQueAtendeTodosOsRequisitos() {
        List<String> faltantes = SenhaForteValidator.validateRequirements("Aves@2026");
        assertThat(faltantes).isEmpty();
    }

    @Test
    void deveRejeitarSenhaMenorQueOitoCaracteres() {
        List<String> faltantes = SenhaForteValidator.validateRequirements("Ab1@xyz");
        assertThat(faltantes).contains("entre 8 e 100 caracteres");
    }

    @Test
    void deveRejeitarSenhaMaiorQueCemCaracteres() {
        String longa = "Aa1@" + "x".repeat(97);
        List<String> faltantes = SenhaForteValidator.validateRequirements(longa);
        assertThat(faltantes).contains("entre 8 e 100 caracteres");
    }

    @Test
    void deveDetectarTodosOsCriteriosFaltantes() {
        List<String> faltantes = SenhaForteValidator.validateRequirements("abc def");
        assertThat(faltantes).containsExactlyInAnyOrder(
                "entre 8 e 100 caracteres",
                "não pode conter espaços",
                "pelo menos uma letra maiúscula",
                "pelo menos um número",
                "pelo menos um caractere especial"
        );
    }
}
