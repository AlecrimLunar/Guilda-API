package br.com.avesderapina.guilda.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.ArrayList;
import java.util.List;

/**
 * Valida a política de senha descrita em RNF001 / RN002:
 * 8 a 100 caracteres, 1 maiúscula, 1 minúscula, 1 número, 1 caractere especial e sem espaços.
 */
public class SenhaForteValidator implements ConstraintValidator<SenhaForte, String> {

    @Override
    public boolean isValid(String senha, ConstraintValidatorContext context) {
        if (senha == null || senha.isEmpty()) {
            return true; // @NotBlank trata obrigatoriedade
        }

        List<String> faltantes = validateRequirements(senha);
        if (faltantes.isEmpty()) {
            return true;
        }

        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(
                "A senha não atende aos requisitos: " + String.join(", ", faltantes) + "."
        ).addConstraintViolation();
        return false;
    }

    public static List<String> validateRequirements(String senha) {
        List<String> faltantes = new ArrayList<>();
        if (senha.length() < 8 || senha.length() > 100) {
            faltantes.add("entre 8 e 100 caracteres");
        }
        if (senha.chars().anyMatch(Character::isWhitespace)) {
            faltantes.add("não pode conter espaços");
        }
        if (senha.chars().noneMatch(Character::isUpperCase)) {
            faltantes.add("pelo menos uma letra maiúscula");
        }
        if (senha.chars().noneMatch(Character::isLowerCase)) {
            faltantes.add("pelo menos uma letra minúscula");
        }
        if (senha.chars().noneMatch(Character::isDigit)) {
            faltantes.add("pelo menos um número");
        }
        if (senha.chars().noneMatch(ch -> !Character.isLetterOrDigit(ch) && !Character.isWhitespace(ch))) {
            faltantes.add("pelo menos um caractere especial");
        }
        return faltantes;
    }
}
