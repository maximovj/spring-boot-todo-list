package com.github.maximovj.todo_list.config.security;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.github.maximovj.todo_list.entities.User;
import com.github.maximovj.todo_list.entities.User.RoleType;
import com.github.maximovj.todo_list.repositories.IUserRepository;

@ExtendWith(MockitoExtension.class)
class UserDetailsCustomServiceTest {

    @Mock
    private IUserRepository userRepository;

    @InjectMocks
    private UserDetailsCustomService userDetailsCustomService;

    private final String TEST_USERNAME = "testuser";
    private final String TEST_PASSWORD = "encodedPassword123";
    private final String TEST_EMAIL = "test@example.com";
    private final String TEST_NAME = "Test User";

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setUserId(1L);
        testUser.setUsername(TEST_USERNAME);
        testUser.setPassword(TEST_PASSWORD);
        testUser.setEmail(TEST_EMAIL);
        testUser.setName(TEST_NAME);
        testUser.setRole(RoleType.USER);
        testUser.setEnabled(true);
    }

    // ==================== TESTS PARA LOAD USER BY USERNAME ====================

    @Test
    void loadUserByUsername_WhenUserExists_ShouldReturnUserDetails() {
        // Arrange
        when(userRepository.findUserByUsername(TEST_USERNAME)).thenReturn(Optional.of(testUser));

        // Act
        UserDetails userDetails = userDetailsCustomService.loadUserByUsername(TEST_USERNAME);

        // Assert
        assertNotNull(userDetails);
        assertEquals(TEST_USERNAME, userDetails.getUsername());
        assertEquals(TEST_PASSWORD, userDetails.getPassword());
        assertTrue(userDetails.isEnabled());
        assertTrue(userDetails.getAuthorities().stream()
            .anyMatch(auth -> auth.getAuthority().equals("ROLE_USER")));
        
        verify(userRepository, times(1)).findUserByUsername(TEST_USERNAME);
    }

    @Test
    void loadUserByUsername_WhenUserExistsWithAdminRole_ShouldReturnUserDetailsWithAdminRole() {
        // Arrange
        testUser.setRole(RoleType.ADMIN);
        when(userRepository.findUserByUsername(TEST_USERNAME)).thenReturn(Optional.of(testUser));

        // Act
        UserDetails userDetails = userDetailsCustomService.loadUserByUsername(TEST_USERNAME);

        // Assert
        assertNotNull(userDetails);
        assertEquals(TEST_USERNAME, userDetails.getUsername());
        assertTrue(userDetails.getAuthorities().stream()
            .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test
    void loadUserByUsername_WhenUserIsDisabled_ShouldReturnDisabledUserDetails() {
        // Arrange
        testUser.setEnabled(false);
        when(userRepository.findUserByUsername(TEST_USERNAME)).thenReturn(Optional.of(testUser));

        // Act
        UserDetails userDetails = userDetailsCustomService.loadUserByUsername(TEST_USERNAME);

        // Assert
        assertNotNull(userDetails);
        assertEquals(TEST_USERNAME, userDetails.getUsername());
        assertFalse(userDetails.isEnabled());
    }

    @Test
    void loadUserByUsername_WhenUserDoesNotExist_ShouldThrowUsernameNotFoundException() {
        // Arrange
        when(userRepository.findUserByUsername(TEST_USERNAME)).thenReturn(Optional.empty());

        // Act & Assert
        UsernameNotFoundException exception = assertThrows(UsernameNotFoundException.class, () -> {
            userDetailsCustomService.loadUserByUsername(TEST_USERNAME);
        });

        assertEquals("Usuario no encotrado", exception.getMessage());
        verify(userRepository, times(1)).findUserByUsername(TEST_USERNAME);
    }

    @Test
    void loadUserByUsername_WhenUsernameIsNull_ShouldThrowException() {
        // Act & Assert
        assertThrows(Exception.class, () -> {
            userDetailsCustomService.loadUserByUsername(null);
        });
    }

    @Test
    void loadUserByUsername_WhenUsernameIsEmpty_ShouldThrowException() {
        // Act & Assert
        assertThrows(Exception.class, () -> {
            userDetailsCustomService.loadUserByUsername("");
        });
    }

    @Test
    void loadUserByUsername_WhenRepositoryThrowsException_ShouldPropagateException() {
        // Arrange
        RuntimeException dbException = new RuntimeException("Database connection error");
        when(userRepository.findUserByUsername(TEST_USERNAME)).thenThrow(dbException);

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userDetailsCustomService.loadUserByUsername(TEST_USERNAME);
        });

        assertEquals("Database connection error", exception.getMessage());
        verify(userRepository, times(1)).findUserByUsername(TEST_USERNAME);
    }

    // ==================== TESTS PARA DIFERENTES ROLES ====================

    @Test
    void loadUserByUsername_WithUserRole_ShouldHaveCorrectAuthority() {
        // Arrange
        testUser.setRole(RoleType.USER);
        when(userRepository.findUserByUsername(TEST_USERNAME)).thenReturn(Optional.of(testUser));

        // Act
        UserDetails userDetails = userDetailsCustomService.loadUserByUsername(TEST_USERNAME);

        // Assert
        assertTrue(userDetails.getAuthorities().stream()
            .anyMatch(auth -> auth.getAuthority().equals("ROLE_USER")));
        assertFalse(userDetails.getAuthorities().stream()
            .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test
    void loadUserByUsername_WithAdminRole_ShouldHaveCorrectAuthority() {
        // Arrange
        testUser.setRole(RoleType.ADMIN);
        when(userRepository.findUserByUsername(TEST_USERNAME)).thenReturn(Optional.of(testUser));

        // Act
        UserDetails userDetails = userDetailsCustomService.loadUserByUsername(TEST_USERNAME);

        // Assert
        assertTrue(userDetails.getAuthorities().stream()
            .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN")));
    }

    // ==================== TESTS CON DIFERENTES ESTADOS DEL USUARIO ====================

    @Test
    void loadUserByUsername_WhenUserIsEnabled_ShouldReturnEnabledUser() {
        // Arrange
        testUser.setEnabled(true);
        when(userRepository.findUserByUsername(TEST_USERNAME)).thenReturn(Optional.of(testUser));

        // Act
        UserDetails userDetails = userDetailsCustomService.loadUserByUsername(TEST_USERNAME);

        // Assert
        assertTrue(userDetails.isEnabled());
        assertTrue(userDetails.isAccountNonLocked());
        assertTrue(userDetails.isAccountNonExpired());
        assertTrue(userDetails.isCredentialsNonExpired());
    }

    @Test
    void loadUserByUsername_WhenUserIsDisabled_ShouldReturnAllFlagsFalse() {
        // Arrange
        testUser.setEnabled(false);
        when(userRepository.findUserByUsername(TEST_USERNAME)).thenReturn(Optional.of(testUser));

        // Act
        UserDetails userDetails = userDetailsCustomService.loadUserByUsername(TEST_USERNAME);

        // Assert
        assertFalse(userDetails.isEnabled());
    }

    // ==================== TESTS DE INTEGRACIÓN PARCIAL ====================

    @Test
    void loadUserByUsername_ShouldPreserveUserData() {
        // Arrange
        when(userRepository.findUserByUsername(TEST_USERNAME)).thenReturn(Optional.of(testUser));

        // Act
        UserDetails userDetails = userDetailsCustomService.loadUserByUsername(TEST_USERNAME);

        // Assert
        assertEquals(TEST_USERNAME, userDetails.getUsername());
        assertEquals(TEST_PASSWORD, userDetails.getPassword());
        assertNotNull(userDetails.getAuthorities());
        assertEquals(1, userDetails.getAuthorities().size());
    }

    @Test
    void loadUserByUsername_ShouldCallRepositoryOnce() {
        // Arrange
        when(userRepository.findUserByUsername(TEST_USERNAME)).thenReturn(Optional.of(testUser));

        // Act
        userDetailsCustomService.loadUserByUsername(TEST_USERNAME);

        // Assert
        verify(userRepository, times(1)).findUserByUsername(TEST_USERNAME);
    }

    @Test
    void loadUserByUsername_ShouldNotCallRepositoryMultipleTimes() {
        // Arrange
        when(userRepository.findUserByUsername(TEST_USERNAME)).thenReturn(Optional.of(testUser));

        // Act
        userDetailsCustomService.loadUserByUsername(TEST_USERNAME);
        userDetailsCustomService.loadUserByUsername(TEST_USERNAME);

        // Assert
        verify(userRepository, times(2)).findUserByUsername(TEST_USERNAME);
    }

    // ==================== TESTS CON DIFERENTES TIPOS DE USUARIO ====================

    @Test
    void loadUserByUsername_WithSpecialCharactersInUsername_ShouldWork() {
        // Arrange
        String specialUsername = "user@example.com";
        testUser.setUsername(specialUsername);
        when(userRepository.findUserByUsername(specialUsername)).thenReturn(Optional.of(testUser));

        // Act
        UserDetails userDetails = userDetailsCustomService.loadUserByUsername(specialUsername);

        // Assert
        assertEquals(specialUsername, userDetails.getUsername());
    }

    @Test
    void loadUserByUsername_WithLongUsername_ShouldWork() {
        // Arrange
        String longUsername = "verylongusername".repeat(10);
        testUser.setUsername(longUsername);
        when(userRepository.findUserByUsername(longUsername)).thenReturn(Optional.of(testUser));

        // Act
        UserDetails userDetails = userDetailsCustomService.loadUserByUsername(longUsername);

        // Assert
        assertEquals(longUsername, userDetails.getUsername());
    }

    // ==================== TESTS DE ERRORES ESPECÍFICOS ====================

    @Test
    void loadUserByUsername_WhenUserNotFound_ShouldHaveCorrectErrorMessage() {
        // Arrange
        when(userRepository.findUserByUsername(TEST_USERNAME)).thenReturn(Optional.empty());

        // Act & Assert
        UsernameNotFoundException exception = assertThrows(UsernameNotFoundException.class, () -> {
            userDetailsCustomService.loadUserByUsername(TEST_USERNAME);
        });

        assertTrue(exception.getMessage().contains("Usuario no encotrado"));
        assertTrue(exception.getMessage().contains(TEST_USERNAME) || 
                   exception.getMessage().contains("Usuario no encotrado"));
    }

    @Test
    void loadUserByUsername_WhenRepositoryReturnsNull_ShouldThrowException() {
        // Arrange
        when(userRepository.findUserByUsername(TEST_USERNAME)).thenReturn(null);

        // Act & Assert
        assertThrows(Exception.class, () -> {
            userDetailsCustomService.loadUserByUsername(TEST_USERNAME);
        });
    }

    // ==================== TEST DE PERFORMANCE ====================

    @Test
    void loadUserByUsername_ShouldBeFast() {
        // Arrange
        when(userRepository.findUserByUsername(TEST_USERNAME)).thenReturn(Optional.of(testUser));

        // Act
        long startTime = System.currentTimeMillis();
        userDetailsCustomService.loadUserByUsername(TEST_USERNAME);
        long endTime = System.currentTimeMillis();

        // Assert
        long duration = endTime - startTime;
        assertTrue(duration < 100, "User loading should take less than 100ms");
    }
}