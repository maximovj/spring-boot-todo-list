package com.github.maximovj.todo_list.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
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
public class AuthControllerTest {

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

    // Global propiedades
    private User testUser;
    private final String TEST_JWT_TOKEN = "jwt.token.123";
    private final String TEST_REFRESH_TOKEN = "refresh.token.123";
    
    // UserLonginInDto
    private UserLonginInDto loginDto;
    private final String name = "Juan Perez";
    private final String email = "juan.perez@example.com";
    private final String confirm_password = "user123";
    private final String role = "USER";
    
    // UserLonginInDto
    private UserRegisterInDto registerDto;
    private final String username = "juan.perez";
    private final String password = "user123";

    @BeforeEach
    void setUp(){
        testUser = new User(null, name, username, email, "encodedPassword", false, User.RoleType.USER);
        loginDto = new UserLonginInDto(username, confirm_password);
        registerDto = new UserRegisterInDto(name, username, email, password, confirm_password, role);
    }

    // ==================== TESTS PARA LOGIN ====================

    @Test
    void login_WithValidCredentials_ShouldReturnAuthResponse() {
        // Arrange
        when(userRepository.findUserByUsername(username)).thenReturn(Optional.of(testUser));
        when(userDetailsCustomService.loadUserByUsername(username)).thenReturn(userDetails);
        when(jwtService.generateToken(userDetails)).thenReturn(TEST_JWT_TOKEN);
        when(jwtService.generateRefreshToken(userDetails)).thenReturn(TEST_REFRESH_TOKEN);

        // Act
        ResponseEntity<?> response = authController.login(loginDto);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody() instanceof AuthResponse);
        
        AuthResponse authResponse = (AuthResponse) response.getBody();
        assertEquals(TEST_JWT_TOKEN, authResponse.getAccessToken());
        assertEquals(TEST_REFRESH_TOKEN, authResponse.getRefreshToken());
        assertEquals(username, authResponse.getUsername());

        // Verificar que se autenticó correctamente
        verify(authenticationManager, times(1)).authenticate(
            new UsernamePasswordAuthenticationToken(username, password)
        );
        verify(userRepository, times(1)).findUserByUsername(username);
        verify(userDetailsCustomService, times(1)).loadUserByUsername(username);
        verify(jwtService, times(1)).generateToken(userDetails);
        verify(jwtService, times(1)).generateRefreshToken(userDetails);
    }

    @Test
    void login_WithInvalidCredentials_ShouldThrowBadCredentialsException() {
        // Arrange
        doThrow(new BadCredentialsException("Invalid credentials"))
            .when(authenticationManager)
            .authenticate(new UsernamePasswordAuthenticationToken(username, password));

        // Act & Assert
        assertThrows(BadCredentialsException.class, () -> {
            authController.login(loginDto);
        });

        verify(authenticationManager, times(1)).authenticate(any());
        verify(userRepository, never()).findUserByUsername(anyString());
        verify(jwtService, never()).generateToken(any());
    }

    @Test
    void login_WhenUserNotFoundAfterAuthentication_ShouldThrowException() {
        // Arrange
        when(userRepository.findUserByUsername(username)).thenReturn(Optional.empty());
        lenient().when(userDetailsCustomService.loadUserByUsername(username)).thenReturn(userDetails);
        lenient().when(jwtService.generateToken(userDetails)).thenReturn(TEST_JWT_TOKEN);
        lenient().when(jwtService.generateRefreshToken(userDetails)).thenReturn(TEST_REFRESH_TOKEN);

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            authController.login(loginDto);
        });

        verify(authenticationManager, times(1)).authenticate(any());
        verify(userRepository, times(1)).findUserByUsername(username);
    }

    // ==================== TESTS PARA REGISTER ====================

    @Test
    void register_WithNewUser_ShouldCreateAndReturnCreated() {
        // Arrange
        when(userRepository.findUserByUsername(username)).thenReturn(Optional.empty());

        try (MockedStatic<UserMapper> mockedMapper = mockStatic(UserMapper.class)) {
            mockedMapper.when(() -> UserMapper.fromRequest(registerDto, passwordEncoder))
                        .thenReturn(testUser);

            // Act
            ResponseEntity<?> response = authController.register(registerDto);

            // Assert
            assertEquals(HttpStatus.CREATED, response.getStatusCode());
            verify(userRepository, times(1)).save(testUser);
            verify(userRepository, times(1)).findUserByUsername(username);
            mockedMapper.verify(() -> UserMapper.fromRequest(registerDto, passwordEncoder), times(1));
        }
    }

    @Test
    void register_WithExistingUsername_ShouldReturnConflict() {
        // Arrange
        when(userRepository.findUserByUsername(username)).thenReturn(Optional.of(testUser));
        
        try (MockedStatic<UserMapper> mockedMapper = mockStatic(UserMapper.class)) {
            
            // Act
            ResponseEntity<?> response = authController.register(registerDto);

            // Assert
            assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
            
            // Verificar que no se intentó guardar
            verify(userRepository, never()).save(any(User.class));
            
            // Verificar que el mapper NO se llamó (porque el usuario ya existe)
            mockedMapper.verify(() -> UserMapper.fromRequest(any(), any()), never());
            
            // Verificar que el passwordEncoder NO se llamó
            verify(passwordEncoder, never()).encode(anyString());
        }
    }

    @Test
    void register_WithNullUsername_ShouldHandleGracefully() {
        // Arrange
        registerDto.setUsername(null);
        when(userRepository.findUserByUsername(null)).thenReturn(Optional.empty());

        try (MockedStatic<UserMapper> mockedMapper = mockStatic(UserMapper.class)) {
            mockedMapper.when(() -> UserMapper.fromRequest(registerDto, passwordEncoder))
                        .thenReturn(testUser);

            // Act
            ResponseEntity<?> response = authController.register(registerDto);

            // Assert
            assertEquals(HttpStatus.CREATED, response.getStatusCode());
            verify(userRepository, times(1)).save(testUser);
        }
    }

    @Test
    void register_WhenRepositoryThrowsException_ShouldPropagateException() {
        // Arrange
        when(userRepository.findUserByUsername(username)).thenReturn(Optional.empty());

        try (MockedStatic<UserMapper> mockedMapper = mockStatic(UserMapper.class)) {
            mockedMapper.when(() -> UserMapper.fromRequest(registerDto, passwordEncoder))
                        .thenReturn(testUser);
            
            doThrow(new RuntimeException("Database error"))
                .when(userRepository).save(testUser);

            // Act & Assert
            assertThrows(RuntimeException.class, () -> {
                authController.register(registerDto);
            });

            verify(userRepository, times(1)).save(testUser);
        }
    }

    // ==================== TEST PARA VALIDACIÓN DE DTO ====================

    @Test
    void login_WithEmptyUsername_ShouldThrowValidationException() {
        // Arrange
        loginDto.setUsername("");
        loginDto.setPassword(password);

        // Act & Assert
        // La validación ocurre antes de llegar al controller
        // Este test verifica que el método maneje la llamada
        assertThrows(Exception.class, () -> {
            authController.login(loginDto);
        });
    }

    @Test
    void register_WithWeakPassword_ShouldPassToEncoder() {
        // Arrange
        String weakPassword = "123";
        registerDto.setConfirm_password(weakPassword);
        
        when(userRepository.findUserByUsername(username)).thenReturn(Optional.empty());
        when(passwordEncoder.encode(weakPassword)).thenReturn("encodedWeakPassword");
        
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        when(userRepository.save(userCaptor.capture())).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        ResponseEntity<?> response = authController.register(registerDto);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        verify(passwordEncoder, times(1)).encode(weakPassword);
        
        User savedUser = userCaptor.getValue();
        assertEquals("encodedWeakPassword", savedUser.getPassword());
    }

    // ==================== TEST DE INTEGRACIÓN PARCIAL ====================

    @Test
    void login_ShouldAuthenticateWithCorrectParameters() {
        // Arrange
        when(userRepository.findUserByUsername(username)).thenReturn(Optional.of(testUser));
        when(userDetailsCustomService.loadUserByUsername(username)).thenReturn(userDetails);
        when(jwtService.generateToken(userDetails)).thenReturn(TEST_JWT_TOKEN);
        when(jwtService.generateRefreshToken(userDetails)).thenReturn(TEST_REFRESH_TOKEN);

        // Act
        authController.login(loginDto);

        // Assert - Verificar que se pasaron los parámetros correctos a authenticate
        verify(authenticationManager).authenticate(argThat(authentication -> 
            authentication.getPrincipal().equals(username) && 
            authentication.getCredentials().equals(password)
        ));
    }

    @Test
    void register_ShouldEncodePasswordBeforeSaving() {
        // Arrange
        when(userRepository.findUserByUsername(username)).thenReturn(Optional.empty());
        when(passwordEncoder.encode(password)).thenReturn("encodedPassword");
        
        // Capturar el usuario que se guarda
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        when(userRepository.save(userCaptor.capture())).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        authController.register(registerDto);

        // Assert
        // Verificar que el encoder fue llamado con la contraseña original
        verify(passwordEncoder, times(1)).encode(password);
        
        // Verificar que el usuario guardado tiene la contraseña codificada
        User savedUser = userCaptor.getValue();
        assertEquals("encodedPassword", savedUser.getPassword());
    }

}
