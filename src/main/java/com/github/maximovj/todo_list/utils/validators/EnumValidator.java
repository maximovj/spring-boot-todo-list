package com.github.maximovj.todo_list.utils.validators;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;

public class EnumValidator implements ConstraintValidator<ValidEnum, String> {

    private Class<? extends Enum<?>> enumClass;

    @Override
    public void initialize(ValidEnum annotation) {
        this.enumClass = annotation.enumClass();
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) return true;

        boolean valid = Arrays.stream(enumClass.getEnumConstants())
                .anyMatch(e -> e.name().equalsIgnoreCase(value));

        if (!valid) {
            String accepted = Arrays.toString(enumClass.getEnumConstants());
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                    "Valor inválido. Valores permitidos: " + accepted
            ).addConstraintViolation();
        }

        return valid;
    }
    
}