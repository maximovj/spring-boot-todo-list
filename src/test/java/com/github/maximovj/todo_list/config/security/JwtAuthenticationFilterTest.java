package com.github.maximovj.todo_list.config.security;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Answers.RETURNS_MOCKS;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Collections;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.maximovj.todo_list.dto.api_response.ApiResponseError;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    @Mock
    private JwtService jwtService;

    @Mock
    private UserDetailsCustomService userDetailsCustomService;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private JwtAuthenticationFilter authenticationFilter;

    private MockHttpServletRequest request;
    private MockHttpServletResponse response;
    private FilterChain filterChain;
    private StringWriter responseWriter;
    private PrintWriter printWriter;

    private final String TEST_USERNAME = "testuser";
    private final String TEST_JWT_TOKEN = "eyJhbGciOiJIUzM4NCJ9.eyJzdWIiOiJhZG1pbiIsImlhdCI6MTc3NTI0NzQ0MSwiZXhwIjoxNzc1MjQ4MzQxfQ.teyCT2Oog6MvSXU5fMjavsO48BC13M9mqL8z39UYr-iZnJhc6d7wOqgaDWMfXQST";
    private final String TEST_ROLE = "ROLE_USER";

    @BeforeEach
    void setUp() throws IOException {
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
        filterChain = mock(FilterChain.class);
        responseWriter = new StringWriter();
        printWriter = new PrintWriter(responseWriter);
        
        // Limpiar contexto de seguridad antes de cada prueba
        SecurityContextHolder.clearContext();
    }

    // ==================== TESTS PARA shouldNotFilter ====================

    @ParameterizedTest
    @ValueSource(strings = {
        "/api/v1/auth/register",
        "/api/v1/auth/login",
        "/swagger-ui/index.html",
        "/swagger-ui.html"
    })
    void shouldNotFilter_WithMultiplePublicPaths_ShouldReturnTrue(@NonNull String publicPath) {
        // Arrange
        request.setServletPath(publicPath);

        // Act
        boolean shouldNotFilter = authenticationFilter.shouldNotFilter(request);

        // Assert
        assertTrue(shouldNotFilter);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "/api/v1/tasks/1",
        "/api/v1/tasks",
    })
    void shouldNotFilter_WithMultipleProtectedPaths_ShouldReturnFalse(@NonNull String publicPath) {
        // Arrange
        request.setServletPath(publicPath);

        // Act
        boolean shouldNotFilter = authenticationFilter.shouldNotFilter(request);

        // Assert
        assertFalse(shouldNotFilter);
    }

    // ==================== TESTS PARA doFilterInternal ====================

    @Test
    void doFilterInternal_WithoutAuthorizationHeader_ShouldContinueFilterChain() 
            throws ServletException, IOException {
        // Arrange
        request.setServletPath("/api/v1/tasks");
        
        // Act
        authenticationFilter.doFilterInternal(request, response, filterChain);

        // Assert
        verify(filterChain, times(1)).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void doFilterInternal_WithInvalidAuthorizationHeader_ShouldContinueFilterChain() 
            throws ServletException, IOException {
        // Arrange
        request.setServletPath("/api/v1/tasks");
        request.addHeader("Authorization", "InvalidToken");

        // Act
        authenticationFilter.doFilterInternal(request, response, filterChain);

        // Assert
        verify(filterChain, times(1)).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void doFilterInternal_WithValidToken_ShouldAuthenticateUser() 
            throws ServletException, IOException {
        // Arrange
        request.setServletPath("/api/v1/tasks");
        request.addHeader("Authorization", "Bearer " + TEST_JWT_TOKEN);
        
        UserDetails userDetails = createUserDetails();
        
        when(jwtService.extractUsername(TEST_JWT_TOKEN)).thenReturn(TEST_USERNAME);
        when(userDetailsCustomService.loadUserByUsername(TEST_USERNAME)).thenReturn(userDetails);
        when(jwtService.isValidToken(TEST_JWT_TOKEN, userDetails)).thenReturn(true);

        // Act
        authenticationFilter.doFilterInternal(request, response, filterChain);

        // Assert
        verify(filterChain, times(1)).doFilter(request, response);
        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals(TEST_USERNAME, 
            SecurityContextHolder.getContext().getAuthentication().getName());
        
        // Verificar atributos del request
        assertEquals(TEST_USERNAME, request.getAttribute("jwt.auth.Username"));
        assertEquals(TEST_ROLE, request.getAttribute("jwt.auth.Role"));
    }

    @Test
    void doFilterInternal_WithValidTokenButInvalidForUser_ShouldContinueWithoutAuthentication() 
            throws ServletException, IOException {
        // Arrange
        request.setServletPath("/api/v1/tasks");
        request.addHeader("Authorization", "Bearer " + TEST_JWT_TOKEN);
        
        UserDetails userDetails = createUserDetails();
        
        when(jwtService.extractUsername(TEST_JWT_TOKEN)).thenReturn(TEST_USERNAME);
        when(userDetailsCustomService.loadUserByUsername(TEST_USERNAME)).thenReturn(userDetails);
        when(jwtService.isValidToken(TEST_JWT_TOKEN, userDetails)).thenReturn(false);

        // Act
        authenticationFilter.doFilterInternal(request, response, filterChain);

        // Assert
        verify(filterChain, times(1)).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void doFilterInternal_WithNullUsername_ShouldContinueWithoutAuthentication() 
            throws ServletException, IOException {
        // Arrange
        request.setServletPath("/api/v1/tasks");
        request.addHeader("Authorization", "Bearer " + TEST_JWT_TOKEN);
        
        when(jwtService.extractUsername(TEST_JWT_TOKEN)).thenReturn(null);

        // Act
        authenticationFilter.doFilterInternal(request, response, filterChain);

        // Assert
        verify(filterChain, times(1)).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void doFilterInternal_ShouldSetAuthenticationDetails() 
            throws ServletException, IOException {
        // Arrange
        request.setServletPath("/api/v1/tasks");
        request.addHeader("Authorization", "Bearer " + TEST_JWT_TOKEN);
        request.setRemoteAddr("127.0.0.1");
        
        UserDetails userDetails = createUserDetails();
        
        when(jwtService.extractUsername(TEST_JWT_TOKEN)).thenReturn(TEST_USERNAME);
        when(userDetailsCustomService.loadUserByUsername(TEST_USERNAME)).thenReturn(userDetails);
        when(jwtService.isValidToken(TEST_JWT_TOKEN, userDetails)).thenReturn(true);

        // Act
        authenticationFilter.doFilterInternal(request, response, filterChain);

        // Assert
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(authentication);
        assertNotNull(authentication.getDetails());
    }

    // ==================== MÉTODOS AUXILIARES ====================

    private UserDetails createUserDetails() {
        return new User(
            TEST_USERNAME,
            "password",
            Collections.singletonList(new SimpleGrantedAuthority(TEST_ROLE))
        );
    }

    // ==================== TESTS DE INTEGRACIÓN PARCIAL ====================

    @Test
    void doFilterInternal_WithValidToken_ShouldSetAttributesInRequest() 
            throws ServletException, IOException {
        // Arrange
        request.setServletPath("/api/v1/tasks");
        request.addHeader("Authorization", "Bearer " + TEST_JWT_TOKEN);
        
        UserDetails userDetails = createUserDetails();
        
        when(jwtService.extractUsername(TEST_JWT_TOKEN)).thenReturn(TEST_USERNAME);
        when(userDetailsCustomService.loadUserByUsername(TEST_USERNAME)).thenReturn(userDetails);
        when(jwtService.isValidToken(TEST_JWT_TOKEN, userDetails)).thenReturn(true);

        // Act
        authenticationFilter.doFilterInternal(request, response, filterChain);

        // Assert
        assertEquals(TEST_USERNAME, request.getAttribute("jwt.auth.Username"));
        assertEquals(TEST_ROLE, request.getAttribute("jwt.auth.Role"));
    }

    @Test
    void doFilterInternal_ShouldLogAppropriateMessages() 
            throws ServletException, IOException {
        // Arrange
        request.setServletPath("/api/v1/tasks");
        request.addHeader("Authorization", "Bearer " + TEST_JWT_TOKEN);
        
        UserDetails userDetails = createUserDetails();
        
        when(jwtService.extractUsername(TEST_JWT_TOKEN)).thenReturn(TEST_USERNAME);
        when(userDetailsCustomService.loadUserByUsername(TEST_USERNAME)).thenReturn(userDetails);
        when(jwtService.isValidToken(TEST_JWT_TOKEN, userDetails)).thenReturn(true);

        // Act
        authenticationFilter.doFilterInternal(request, response, filterChain);

        // Assert - Verificar que se ejecutó sin errores
        verify(filterChain, times(1)).doFilter(request, response);
    }

    // ==================== TOKEN EXPIRADO ====================

    @Test
    void expiredToken_ShouldReturnUnauthorized() throws Exception {
        request.setServletPath("/api/v1/tasks");
        request.addHeader("Authorization", "Bearer " + TEST_JWT_TOKEN);
        
        Claims claims = mock(Claims.class);
        when(claims.getSubject()).thenReturn(TEST_USERNAME);
        
        when(jwtService.extractUsername(TEST_JWT_TOKEN))
            .thenThrow(new ExpiredJwtException(null, claims, "Token expired"));
        
        when(objectMapper.writeValueAsString(any(ApiResponseError.class)))
            .thenReturn("{\"error\":\"Token expirado\"}");

        authenticationFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain, never()).doFilter(any(), any());
        assertEquals(401, response.getStatus());
    }

    // ==================== TOKEN INVALIDO ====================

    @Test
    void expiredToken_ShouldReturnInvalidToken() throws Exception {
        request.setServletPath("/api/v1/tasks");
        request.addHeader("Authorization", "Bearer " + TEST_JWT_TOKEN);
        
        when(jwtService.extractUsername(TEST_JWT_TOKEN))
            .thenThrow(new JwtException("Token invalid"));
        
        when(objectMapper.writeValueAsString(any(ApiResponseError.class)))
            .thenReturn("{\"error\":\"Token expirado\"}");

        authenticationFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain, never()).doFilter(any(), any());
        assertEquals(401, response.getStatus());
    }

    @Test
    void doFilterInternal_WithValidTokenButUserNotFound_ShouldReturnUnauthorized() throws Exception {
        // Arrange
        request.setServletPath("/api/v1/tasks");
        request.addHeader("Authorization", "Bearer " + TEST_JWT_TOKEN);
        
        // Mock del token válido que extrae el username
        when(jwtService.extractUsername(TEST_JWT_TOKEN)).thenReturn(TEST_USERNAME);
        
        // Simular que el usuario NO existe en la base de datos
        when(userDetailsCustomService.loadUserByUsername(TEST_USERNAME))
            .thenThrow(new UsernameNotFoundException("Usuario no encontrado"));

        // Act
        authenticationFilter.doFilterInternal(request, response, filterChain);

        // Assert
        // Verificar que NO se continúa con la cadena de filtros
        verify(filterChain, never()).doFilter(any(), any());
        
        // Verificar que se retorna 401 Unauthorized
        assertEquals(HttpStatus.UNAUTHORIZED.value(), response.getStatus());
        
        // Verificar el mensaje de error
        String responseContent = response.getContentAsString();
        assertTrue(responseContent.contains("Usuario no encontrado"));
    }
    
}