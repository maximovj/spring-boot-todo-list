package com.github.maximovj.todo_list.config;

import com.github.maximovj.todo_list.dto.api_response.ApiErrorDto;
import com.github.maximovj.todo_list.dto.api_response.ApiResponseError;
import com.github.maximovj.todo_list.exceptions.*;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import lombok.extern.slf4j.Slf4j;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@Slf4j
public class GlobalExceptionHandlerTest {

    @InjectMocks
    private GlobalExceptionHandler exceptionHandler;

    private List<ApiErrorDto> errors;

    @BeforeEach
    void setUp() {
        errors = List.of();
    }

    // ==================== EXCEPCIONES PERSONALIZADAS ====================

    @Test
    void handleBaseException_WhenBadRequestException_ShouldReturnBadRequest() {
        // Arrange
        String error = "Bad request error";
        int status_code = 400;
        List<ApiErrorDto> errors = List.of(new ApiErrorDto("field", "error message"));
        BadRequestException exception = new BadRequestException(error, errors);

        // Act
        ResponseEntity<?> response = exceptionHandler.handleBaseException(exception);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody() instanceof ApiResponseError);
        
        @SuppressWarnings("unchecked")
        ApiResponseError<Object> body = (ApiResponseError<Object>) response.getBody();
        assertEquals(error, body.getError());
        assertFalse(errors.isEmpty());
        assertEquals((String) errors.get(0).getContext(), "error message");
        assertEquals(status_code, HttpStatus.BAD_REQUEST.value());
    }

    @Test
    void handleBaseException_WhenNotFoundException_ShouldReturnNotFound() {
        // Arrange
        String errorMessage = "Resource not found";
        NotFoundException exception = new NotFoundException(errorMessage);

        // Act
        ResponseEntity<?> response = exceptionHandler.handleBaseException(exception);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void handleBaseException_WhenResourceNotFoundException_ShouldReturnNotFound() {
        // Arrange
        String errorMessage = "Resource not found";
        ResourceNotFoundException exception = new ResourceNotFoundException(errorMessage);

        // Act
        ResponseEntity<?> response = exceptionHandler.handleBaseException(exception);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void handleBaseException_WhenGenericCustomException_ShouldReturnInternalServerError() {
        // Arrange
        String errorMessage = "Generic error";
        BaseCustomException exception = new BaseCustomException(errorMessage);

        // Act
        ResponseEntity<?> response = exceptionHandler.handleBaseException(exception);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    // ==================== EXCEPCIÓN GENÉRICA ====================

    @Test
    void handleGeneric_ShouldReturnInternalServerError() {
        // Arrange
        Exception exception = new RuntimeException("Unexpected error");

        // Act
        ResponseEntity<?> response = exceptionHandler.handleGeneric(exception);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        
        @SuppressWarnings("unchecked")
        ApiResponseError<Object> body = (ApiResponseError<Object>) response.getBody();
        assertEquals("Hubo un error interno en el servidor", body.getError());
        assertNotNull(body.getErrors());
        assertTrue(body.getErrors().size() >= 2);
    }

    // ==================== TOKEN EXCEPCIONES ====================

    @Test
    void handleJwtException_ShouldReturnUnauthorized() {
        // Arrange
        JwtException exception = new JwtException("Invalid token signature");

        // Act
        ResponseEntity<?> response = exceptionHandler.handleJwtException(exception);

        // Assert
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        
        @SuppressWarnings("unchecked")
        ApiResponseError<Object> body = (ApiResponseError<Object>) response.getBody();
        assertEquals("Token inválido", body.getError());
    }

    @Test
    void handleInvalidToken_ShouldReturnUnauthorized() {
        // Arrange
        String errorMessage = "Token has expired";
        InvalidTokenException exception = new InvalidTokenException(errorMessage);

        // Act
        ResponseEntity<?> response = exceptionHandler.handleInvalidToken(exception);

        // Assert
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        
        @SuppressWarnings("unchecked")
        ApiResponseError<Object> body = (ApiResponseError<Object>) response.getBody();
        assertEquals(errorMessage, body.getError());
    }

    // ==================== SEGURIDAD ====================

    @Test
    void handleAccessDenied_ShouldReturnForbidden() {
        // Arrange
        AccessDeniedException exception = new AccessDeniedException("Access denied");

        // Act
        ResponseEntity<?> response = exceptionHandler.handleAccessDenied(exception);

        // Assert
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        
        @SuppressWarnings("unchecked")
        ApiResponseError<Object> body = (ApiResponseError<Object>) response.getBody();
        assertEquals("No permitido", body.getError());
    }

    // ==================== ERRORES DE BD ====================

    @Test
    void handleDataIntegrity_ShouldReturnBadRequest() {
        // Arrange
        Throwable cause = new Throwable("Duplicate entry 'user@test.com' for key 'email'");
        DataIntegrityViolationException exception = mock(DataIntegrityViolationException.class);
        when(exception.getCause()).thenReturn(cause);
        when(exception.getMostSpecificCause()).thenReturn(cause);

        // Act
        ResponseEntity<?> response = exceptionHandler.handleDataIntegrity(exception);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        
        @SuppressWarnings("unchecked")
        ApiResponseError<Object> body = (ApiResponseError<Object>) response.getBody();
        assertEquals("Violación de integridad de datos", body.getError());
        assertNotNull(body.getErrors());
    }

    // ==================== AUTENTICACIÓN ====================

    @Test
    void handleBadCredentials_ShouldReturnUnauthorized() {
        // Arrange
        BadCredentialsException exception = new BadCredentialsException("Bad credentials");

        // Act
        ResponseEntity<?> response = exceptionHandler.handleBadCredentials(exception);

        // Assert
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        
        @SuppressWarnings("unchecked")
        ApiResponseError<Object> body = (ApiResponseError<Object>) response.getBody();
        assertEquals("Credenciales incorrectas", body.getError());
    }

    @Test
    void handleDisabled_ShouldReturnUnauthorized() {
        // Arrange
        DisabledException exception = new DisabledException("User is disabled");

        // Act
        ResponseEntity<?> response = exceptionHandler.handleDisabled(exception);

        // Assert
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        
        @SuppressWarnings("unchecked")
        ApiResponseError<Object> body = (ApiResponseError<Object>) response.getBody();
        assertEquals("Esta cuenta está desactivada", body.getError());
    }

    // ==================== ENDPOINTS ====================

    @Test
    void handleNotFound_ShouldReturnNotFound() {
        // Arrange
        NoHandlerFoundException exception = mock(NoHandlerFoundException.class);
        when(exception.getCause()).thenReturn(null);
        when(exception.getMessage()).thenReturn("No handler found");

        // Act
        ResponseEntity<?> response = exceptionHandler.handleNotFound(exception);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        
        @SuppressWarnings("unchecked")
        ApiResponseError<Object> body = (ApiResponseError<Object>) response.getBody();
        assertEquals("Recurso no encontrado", body.getError());
    }

    @Test
    void handleMethodNotSupported_ShouldReturnMethodNotAllowed() {
        // Arrange
        HttpRequestMethodNotSupportedException exception = mock(HttpRequestMethodNotSupportedException.class);
        when(exception.getCause()).thenReturn(new Throwable("Http Request Method Not Supported Exception"));
        when(exception.getMessage()).thenReturn("POST method not supported");

        // Act
        ResponseEntity<?> response = exceptionHandler.handleMethodNotSupported(exception);

        // Assert
        assertEquals(HttpStatus.METHOD_NOT_ALLOWED, response.getStatusCode());
        
        @SuppressWarnings("unchecked")
        ApiResponseError<Object> body = (ApiResponseError<Object>) response.getBody();
        assertEquals("Método HTTP no permitido", body.getError());
    }

    // ==================== PARÁMETROS ====================

    @Test
    void handleTypeMismatch_ShouldReturnBadRequest() {
        // Arrange
        MethodArgumentTypeMismatchException exception = mock(MethodArgumentTypeMismatchException.class);
        when(exception.getCause()).thenReturn(new Throwable("Type mismatch"));
        when(exception.getMostSpecificCause()).thenReturn(new Throwable("Type mismatch"));
        when(exception.getMessage()).thenReturn("Failed to convert value");
        when(exception.getName()).thenReturn("id");
        when(exception.getValue()).thenReturn("abc");

        // Act
        ResponseEntity<?> response = exceptionHandler.handleTypeMismatch(exception);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        
        @SuppressWarnings("unchecked")
        ApiResponseError<Object> body = (ApiResponseError<Object>) response.getBody();
        assertEquals("Tipo de dato incorrecto", body.getError());
    }

    @Test
    void handleMissingRequestParam_ShouldReturnBadRequest() {
        // Arrange
        MissingServletRequestParameterException exception = mock(MissingServletRequestParameterException.class);
        when(exception.getCause()).thenReturn(new Throwable("Required parameter 'page' is missing"));
        when(exception.getMessage()).thenReturn("Required parameter 'page' is missing");
        when(exception.getParameterName()).thenReturn("page");

        // Act
        ResponseEntity<?> response = exceptionHandler.handleMissingRequestParam(exception);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        
        @SuppressWarnings("unchecked")
        ApiResponseError<Object> body = (ApiResponseError<Object>) response.getBody();
        assertEquals("Falta un parámetro requerido", body.getError());
    }

    // ==================== VALIDACIONES ====================

    @Test
    void handleConstraintViolation_ShouldReturnBadRequest() {
        // Arrange
        ConstraintViolationException exception = mock(ConstraintViolationException.class);
        
        @SuppressWarnings("unchecked")
        ConstraintViolation<Object> violation = mock(ConstraintViolation.class);
        Path path = mock(Path.class);
        when(path.toString()).thenReturn("id");
        when(violation.getPropertyPath()).thenReturn(path);
        when(violation.getMessage()).thenReturn("must be greater than 0");
        
        Set<ConstraintViolation<?>> violations = new HashSet<>();
        violations.add(violation);
        
        when(exception.getConstraintViolations()).thenAnswer(invocation -> violations);

        // Act
        ResponseEntity<?> response = exceptionHandler.handleConstraintViolation(exception);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        
        @SuppressWarnings("unchecked")
        ApiResponseError<Object> body = (ApiResponseError<Object>) response.getBody();
        log.info("Message", body.getError());
        assertEquals("Parámetros inválidos", body.getError());
        assertNotNull(body.getErrors());
    }

    // ==================== JSON ====================

    @Test
    void handleInvalidJson_ShouldReturnBadRequest() {
        // Arrange
        HttpMessageNotReadableException exception = mock(HttpMessageNotReadableException.class);
        when(exception.getMessage()).thenReturn("JSON parse error");
        when(exception.getCause()).thenReturn(new RuntimeException("Malformed JSON"));
        when(exception.getMostSpecificCause()).thenReturn(new Throwable("Malformed JSON"));

        // Act
        ResponseEntity<?> response = exceptionHandler.handleInvalidJson(exception);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        
        @SuppressWarnings("unchecked")
        ApiResponseError<Object> body = (ApiResponseError<Object>) response.getBody();
        assertEquals("El cuerpo de la petición tiene un JSON inválido", body.getError());
    }

    // ==================== VALIDACIÓN DE CAMPOS ====================

    @Test
    void handleValidationErrors_ShouldReturnBadRequest() {
        // Arrange
        MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
        org.springframework.validation.BindingResult bindingResult = mock(org.springframework.validation.BindingResult.class);
        
        org.springframework.validation.FieldError fieldError = mock(org.springframework.validation.FieldError.class);
        when(fieldError.getField()).thenReturn("email");
        when(fieldError.getDefaultMessage()).thenReturn("Email should be valid");
        
        List<org.springframework.validation.FieldError> fieldErrors = List.of(fieldError);
        when(bindingResult.getFieldErrors()).thenReturn(fieldErrors);
        when(exception.getBindingResult()).thenReturn(bindingResult);

        // Act
        ResponseEntity<?> response = exceptionHandler.handleValidationErrors(exception);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        
        @SuppressWarnings("unchecked")
        ApiResponseError<Object> body = (ApiResponseError<Object>) response.getBody();
        assertEquals("Error en la validación", body.getError());
        assertNotNull(body.getErrors());
        assertEquals(1, body.getErrors().size());
        
        ApiErrorDto error = body.getErrors().get(0);
        assertEquals("email", error.getField());
        assertEquals("Email should be valid", (String) error.getContext());
    }

}
