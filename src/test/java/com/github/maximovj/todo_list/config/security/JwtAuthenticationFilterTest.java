package com.github.maximovj.todo_list.config.security;

import static org.junit.jupiter.api.Assertions.*;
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
import org.springframework.lang.NonNull;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import com.fasterxml.jackson.databind.ObjectMapper;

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
    private final String TEST_JWT_TOKEN = "valid.jwt.token";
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

    @Test
    void shouldNotFilter_WithPublicPath_ShouldReturnTrue() {
        // Arrange
        request.setServletPath("/api/v1/auth/login");

        // Act
        boolean shouldNotFilter = authenticationFilter.shouldNotFilter(request);

        // Assert
        assertTrue(shouldNotFilter);
    }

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

    @Test
    void shouldNotFilter_WithProtectedPath_ShouldReturnFalse() {
        // Arrange
        request.setServletPath("/api/v1/tasks");

        // Act
        boolean shouldNotFilter = authenticationFilter.shouldNotFilter(request);

        // Assert
        assertFalse(shouldNotFilter);
    }

    @Test
    void shouldNotFilter_WithProtectedPathWithParams_ShouldReturnFalse() {
        // Arrange
        request.setServletPath("/api/v1/tasks/1");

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
    
}