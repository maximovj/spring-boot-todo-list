package com.github.maximovj.todo_list.utils.mappers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.aspectj.lang.annotation.Before;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.github.maximovj.todo_list.dto.auth.UserRegisterInDto;
import com.github.maximovj.todo_list.entities.User;
import com.github.maximovj.todo_list.entities.User.RoleType;

@ExtendWith(MockitoExtension.class)
public class UserMapperTest {

    @Mock
    private PasswordEncoder passwordEncoder;

    private UserRegisterInDto registerDto;

    @BeforeEach
    void setUp() {
        registerDto = new UserRegisterInDto();
        registerDto.setUsername("testuser");
        registerDto.setPassword("password123");
        registerDto.setConfirm_password("password123");
        registerDto.setName("Test User");
        registerDto.setEmail("test@example.com");
        registerDto.setRole("USER");
    }

    @Test
    void fromRequest_ShouldMapAllFields() {
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");

        User user = UserMapper.fromRequest(registerDto, passwordEncoder);

        assertEquals("testuser", user.getUsername());
        assertEquals("encodedPassword", user.getPassword());
        assertEquals("Test User", user.getName());
        assertEquals("test@example.com", user.getEmail());
        assertEquals(RoleType.USER, user.getRole());
        assertTrue(user.isEnabled());
        
        verify(passwordEncoder).encode("password123");
    }

    @Test
    void fromRequest_ShouldEncodePassword() {
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");

        User user = UserMapper.fromRequest(registerDto, passwordEncoder);

        assertNotEquals("password123", user.getPassword());
        assertEquals("encodedPassword", user.getPassword());
    }

    @Test
    void fromRequest_WithAdminRole_ShouldSetAdmin() {
        registerDto.setRole("ADMIN");
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");

        User user = UserMapper.fromRequest(registerDto, passwordEncoder);

        assertEquals(RoleType.ADMIN, user.getRole());
    }

    @Test
    void fromRequest_WithLowerCaseRole_ShouldWork() {
        registerDto.setRole("admin");
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");

        User user = UserMapper.fromRequest(registerDto, passwordEncoder);

        assertEquals(RoleType.ADMIN, user.getRole());
    }

}
