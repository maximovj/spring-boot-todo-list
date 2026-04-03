package com.github.maximovj.todo_list.utils.validators;

import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnumValidatorTest {

    @Mock
    private ConstraintValidatorContext context;
    
    @Mock
    private ConstraintValidatorContext.ConstraintViolationBuilder violationBuilder;
    
    private EnumValidator validator;
    
    // Enum de prueba
    private enum Status {
        ACTIVE, INACTIVE, PENDING
    }
    
    // Anotación de prueba
    private static class TestValidEnum implements ValidEnum {
        @Override
        public Class<? extends Enum<?>> enumClass() {
            return Status.class;
        }
        
        @Override
        public Class<? extends java.lang.annotation.Annotation> annotationType() {
            return ValidEnum.class;
        }

        @Override
        public String message() {
            // TODO Auto-generated method stub
            throw new UnsupportedOperationException("Unimplemented method 'message'");
        }

        @Override
        public Class<?>[] groups() {
            // TODO Auto-generated method stub
            throw new UnsupportedOperationException("Unimplemented method 'groups'");
        }

        @Override
        public Class<? extends Payload>[] payload() {
            // TODO Auto-generated method stub
            throw new UnsupportedOperationException("Unimplemented method 'payload'");
        }
    }
    
    @BeforeEach
    void setUp() {
        validator = new EnumValidator();
        validator.initialize(new TestValidEnum());
    }
    
    @Test
    void isValid_WhenValueIsNull_ShouldReturnTrue() {
        // Act & Assert
        assertTrue(validator.isValid(null, context));
        verifyNoInteractions(context);
    }
    
    @Test
    void isValid_WhenValueIsValid_ShouldReturnTrue() {
        // Act & Assert
        assertTrue(validator.isValid("ACTIVE", context));
        assertTrue(validator.isValid("active", context)); // Case insensitive
        assertTrue(validator.isValid("InActive", context));
        assertTrue(validator.isValid("pending", context));
        verifyNoInteractions(context);
    }
    
    @Test
    void isValid_WhenValueIsInvalid_ShouldReturnFalseAndBuildViolation() {
        // Arrange
        when(context.buildConstraintViolationWithTemplate(anyString())).thenReturn(violationBuilder);
        
        // Act
        boolean result = validator.isValid("INVALID_VALUE", context);
        
        // Assert
        assertFalse(result);
        verify(context).disableDefaultConstraintViolation();
        verify(context).buildConstraintViolationWithTemplate(contains("Valor inválido"));
        verify(context.buildConstraintViolationWithTemplate(anyString())).addConstraintViolation();
    }
    
    @Test
    void isValid_WithDifferentCase_ShouldBeCaseInsensitive() {
        // Act & Assert
        assertTrue(validator.isValid("active", context));
        assertTrue(validator.isValid("ACTIVE", context));
        assertTrue(validator.isValid("Active", context));
        assertTrue(validator.isValid("inactive", context));
        assertTrue(validator.isValid("PENDING", context));
    }
}