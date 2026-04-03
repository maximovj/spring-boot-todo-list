package com.github.maximovj.todo_list.utils.validators;

import com.github.maximovj.todo_list.dto.auth.UserRegisterInDto;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PasswordMatchesValidator implements ConstraintValidator<PasswordMatches, UserRegisterInDto> {

    @Override
    public boolean isValid(UserRegisterInDto dto, ConstraintValidatorContext context) {

        if (dto.getPassword() == null || dto.getConfirm_password() == null) {
            return true; // otras validaciones se encargan
        }

        boolean matches = dto.getPassword().equals(dto.getConfirm_password());

        if (!matches) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Las contraseñas no coinciden")
                   .addPropertyNode("confirm_password")
                   .addConstraintViolation();
        }

        return matches;
    }
}