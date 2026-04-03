package com.github.maximovj.todo_list.controllers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.github.maximovj.todo_list.config.security.JwtService;
import com.github.maximovj.todo_list.config.security.UserDetailsCustomService;
import com.github.maximovj.todo_list.dto.auth.AuthResponse;
import com.github.maximovj.todo_list.dto.auth.UserLonginInDto;
import com.github.maximovj.todo_list.dto.auth.UserRegisterInDto;
import com.github.maximovj.todo_list.entities.User;
import com.github.maximovj.todo_list.repositories.IUserRepository;
import com.github.maximovj.todo_list.utils.mappers.UserMapper;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserDetailsCustomService userDetailsCustomService;

    @Mock
    private JwtService jwtService;

    @Mock
    private IUserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserDetails userDetails;

    @InjectMocks
    private AuthController authController;

    private User testUser;
    private UserLonginInDto loginDto;
    private UserRegisterInDto registerDto;
    
    private final String TEST_USERNAME = "testuser";
    private final String TEST_PASSWORD = "password123";
    private final String TEST_TOKEN = "jwt.token.123";
    private final String TEST_REFRESH_TOKEN = "refresh.token.123";

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setUserId(1L);
        testUser.setUsername(TEST_USERNAME);
        testUser.setPassword("encodedPassword");

        loginDto = new UserLonginInDto();
        loginDto.setUsername(TEST_USERNAME);
        loginDto.setPassword(TEST_PASSWORD);

        registerDto = new UserRegisterInDto();
        registerDto.setUsername(TEST_USERNAME);
        registerDto.setPassword(TEST_PASSWORD);
        registerDto.setConfirm_password(TEST_PASSWORD);
        registerDto.setEmail("test@example.com");
        registerDto.setName("Test User");
        registerDto.setRole("USER");
    }

    // ==================== LOGIN TESTS ====================

    @Test
    void login_WithValidCredentials_ShouldReturnAuthResponse() {
        // Arrange
        when(userRepository.findUserByUsername(TEST_USERNAME)).thenReturn(Optional.of(testUser));
        when(userDetailsCustomService.loadUserByUsername(TEST_USERNAME)).thenReturn(userDetails);
        when(jwtService.generateToken(userDetails)).thenReturn(TEST_TOKEN);
        when(jwtService.generateRefreshToken(userDetails)).thenReturn(TEST_REFRESH_TOKEN);

        // Act
        ResponseEntity<?> response = authController.login(loginDto);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody() instanceof AuthResponse);
        
        AuthResponse authResponse = (AuthResponse) response.getBody();
        assertEquals(TEST_TOKEN, authResponse.getAccessToken());
        assertEquals(TEST_REFRESH_TOKEN, authResponse.getRefreshToken());
        assertEquals(TEST_USERNAME, authResponse.getUsername());
        
        verify(authenticationManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userRepository, times(1)).findUserByUsername(TEST_USERNAME);
        verify(jwtService, times(1)).generateToken(userDetails);
    }

    // ==================== REGISTER TESTS ====================

    @Test
    void register_WithNewUser_ShouldReturnCreated() {
        // Arrange
        when(userRepository.findUserByUsername(TEST_USERNAME)).thenReturn(Optional.empty());

        try (MockedStatic<UserMapper> mockedMapper = mockStatic(UserMapper.class)) {
            mockedMapper.when(() -> UserMapper.fromRequest(registerDto, passwordEncoder))
                        .thenReturn(testUser);

            // Act
            ResponseEntity<?> response = authController.register(registerDto);

            // Assert
            assertEquals(HttpStatus.CREATED, response.getStatusCode());
            verify(userRepository, times(1)).save(testUser);
            verify(userRepository, times(1)).findUserByUsername(TEST_USERNAME);
            mockedMapper.verify(() -> UserMapper.fromRequest(registerDto, passwordEncoder), times(1));
        }
    }

    @Test
    void register_WithExistingUsername_ShouldReturnConflict() {
        // Arrange
        when(userRepository.findUserByUsername(TEST_USERNAME)).thenReturn(Optional.of(testUser));

        // Act
        ResponseEntity<?> response = authController.register(registerDto);

        // Assert
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        verify(userRepository, never()).save(any(User.class));
        verify(userRepository, times(1)).findUserByUsername(TEST_USERNAME);
    }
}