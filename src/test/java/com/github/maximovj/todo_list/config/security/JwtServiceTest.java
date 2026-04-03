package com.github.maximovj.todo_list.config.security;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;

import com.github.maximovj.todo_list.config.properties.JwtProperties;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {

    @Mock
    private JwtProperties jwtProperties;

    @InjectMocks
    private JwtService jwtService;

    private final String TEST_SECRET_KEY = "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970";
    private final String TEST_USERNAME = "testuser";
    private final Long EXPIRATION_TIME = 3600000L; // 1 hora
    private final Long REFRESH_EXPIRATION_TIME = 86400000L; // 24 horas

    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        userDetails = mock(UserDetails.class);
        when(userDetails.getUsername()).thenReturn(TEST_USERNAME);
        when(jwtProperties.getSecretKey()).thenReturn(TEST_SECRET_KEY);
        when(jwtProperties.getExpirationTime()).thenReturn(EXPIRATION_TIME);

        lenient().when(jwtProperties.getRefreshExpiration()).thenReturn(REFRESH_EXPIRATION_TIME);
    }

    // ==================== TESTS PARA GENERATE TOKEN ====================

    @Test
    void generateToken_WithUserDetails_ShouldReturnValidToken() {
        // Act
        String token = jwtService.generateToken(userDetails);

        // Assert
        assertNotNull(token);
        assertFalse(token.isEmpty());
        
        // Verificar que se puede extraer el username
        String extractedUsername = jwtService.extractUsername(token);
        assertEquals(TEST_USERNAME, extractedUsername);
    }

    @Test
    void generateRefreshToken_ShouldReturnValidToken() {
        // Act
        String refreshToken = jwtService.generateRefreshToken(userDetails);

        // Assert
        assertNotNull(refreshToken);
        assertFalse(refreshToken.isEmpty());
        
        String extractedUsername = jwtService.extractUsername(refreshToken);
        assertEquals(TEST_USERNAME, extractedUsername);
    }

    @Test
    void generateToken_ShouldHaveCorrectExpiration() {
        // Act
        String token = jwtService.generateToken(userDetails);
        
        // Assert
        Date expiration = jwtService.extractClaims(token, Claims::getExpiration);
        Date now = new Date();
        Date expectedExpiration = new Date(now.getTime() + EXPIRATION_TIME);
        
        // Permitir una pequeña diferencia de milisegundos
        long difference = Math.abs(expiration.getTime() - expectedExpiration.getTime());
        assertTrue(difference < 1000, "Expiration time should be within 1 second");
    }

    @Test
    void generateToken_ShouldHaveCorrectIssuedAt() {
        // Act
        String token = jwtService.generateToken(userDetails);
        
        // Assert
        Date issuedAt = jwtService.extractClaims(token, Claims::getIssuedAt);
        Date now = new Date();
        
        long difference = Math.abs(issuedAt.getTime() - now.getTime());
        assertTrue(difference < 1000, "Issued at time should be within 1 second");
    }

    // ==================== TESTS PARA VALIDAR TOKEN ====================

    @Test
    void isValidToken_WithValidToken_ShouldReturnTrue() {
        // Arrange
        String token = jwtService.generateToken(userDetails);
        
        // Act
        boolean isValid = jwtService.isValidToken(token, userDetails);
        
        // Assert
        assertTrue(isValid);
    }

    @Test
    void isValidToken_WithInvalidUsername_ShouldReturnFalse() {
        // Arrange
        String token = jwtService.generateToken(userDetails);
        UserDetails differentUser = mock(UserDetails.class);
        when(differentUser.getUsername()).thenReturn("differentuser");
        
        // Act
        boolean isValid = jwtService.isValidToken(token, differentUser);
        
        // Assert
        assertFalse(isValid);
    }

    @Test
    void isValidToken_WithModifiedToken_ShouldThrowException() {
        // Arrange
        String originalToken = jwtService.generateToken(userDetails);
        String modifiedToken = originalToken.substring(0, originalToken.length() - 2) + "xx";
        
        // Act & Assert
        assertThrows(Exception.class, () -> {
            jwtService.isValidToken(modifiedToken, userDetails);
        });
    }

    // ==================== TESTS PARA EXTRACT USERNAME ====================

    @Test
    void extractUsername_WithValidToken_ShouldReturnUsername() {
        // Arrange
        String token = jwtService.generateToken(userDetails);
        
        // Act
        String username = jwtService.extractUsername(token);
        
        // Assert
        assertEquals(TEST_USERNAME, username);
    }

    // ==================== TESTS PARA EXTRACT CLAIMS ====================

    @Test
    void extractClaims_ForExpiration_ShouldReturnFutureDate() {
        // Arrange
        String token = jwtService.generateToken(userDetails);
        
        // Act
        Date expiration = jwtService.extractClaims(token, Claims::getExpiration);
        
        // Assert
        assertTrue(expiration.after(new Date()));
    }

    // ==================== TESTS DE PERFORMANCE ====================

    @Test
    void generateToken_ShouldBeFast() {
        // Act
        long startTime = System.currentTimeMillis();
        String token = jwtService.generateToken(userDetails);
        long endTime = System.currentTimeMillis();
        
        // Assert
        assertNotNull(token);
        long duration = endTime - startTime;
        assertTrue(duration < 100, "Token generation should take less than 100ms");
    }

    // ==================== TESTS DE INTEGRACIÓN PARCIAL ====================

    @Test
    void tokenGenerationAndValidation_ShouldWorkInCycle() {
        // Arrange & Act
        String token = jwtService.generateToken(userDetails);
        
        // Assert
        assertTrue(jwtService.isValidToken(token, userDetails));
        
        String extractedUsername = jwtService.extractUsername(token);
        assertEquals(TEST_USERNAME, extractedUsername);
        
        // El token no debe haber expirado
        Date expiration = jwtService.extractClaims(token, Claims::getExpiration);
        assertTrue(expiration.after(new Date()));
    }

}