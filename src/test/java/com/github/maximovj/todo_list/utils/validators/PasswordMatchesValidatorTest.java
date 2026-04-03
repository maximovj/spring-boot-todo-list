package com.github.maximovj.todo_list.utils.validators;

import com.github.maximovj.todo_list.dto.auth.UserRegisterInDto;
import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PasswordMatchesValidatorTest {

    @Mock
    private ConstraintValidatorContext context;
    
    @Mock
    private ConstraintValidatorContext.ConstraintViolationBuilder violationBuilder;
    
    @Mock
    private ConstraintValidatorContext.ConstraintViolationBuilder.NodeBuilderCustomizableContext nodeBuilder;
    
    private PasswordMatchesValidator validator;
    
    @BeforeEach
    void setUp() {
        validator = new PasswordMatchesValidator();
    }
    
    @Test
    void isValid_WhenPasswordsMatch_ShouldReturnTrue() {
        // Arrange
        UserRegisterInDto dto = new UserRegisterInDto();
        dto.setPassword("password123");
        dto.setConfirm_password("password123");
        
        // Act
        boolean result = validator.isValid(dto, context);
        
        // Assert
        assertTrue(result);
        verifyNoInteractions(context);
    }
    
    @Test
    void isValid_WhenPasswordsDoNotMatch_ShouldReturnFalse() {
        // Arrange
        UserRegisterInDto dto = new UserRegisterInDto();
        dto.setPassword("password123");
        dto.setConfirm_password("different456");
        
        when(context.buildConstraintViolationWithTemplate("Las contraseñas no coinciden"))
            .thenReturn(violationBuilder);
        when(violationBuilder.addPropertyNode("confirm_password"))
            .thenReturn(nodeBuilder);
        
        // Act
        boolean result = validator.isValid(dto, context);
        
        // Assert
        assertFalse(result);
        verify(context).disableDefaultConstraintViolation();
        verify(context).buildConstraintViolationWithTemplate("Las contraseñas no coinciden");
        verify(violationBuilder).addPropertyNode("confirm_password");
        verify(nodeBuilder).addConstraintViolation();
    }
    
    @Test
    void isValid_WhenPasswordsAreNull_ShouldReturnTrue() {
        // Arrange
        UserRegisterInDto dto = new UserRegisterInDto();
        dto.setPassword(null);
        dto.setConfirm_password(null);
        
        // Act
        boolean result = validator.isValid(dto, context);
        
        // Assert
        assertTrue(result);
        verifyNoInteractions(context);
    }
}