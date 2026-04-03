package com.github.maximovj.todo_list.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.github.maximovj.todo_list.entities.User;
import com.github.maximovj.todo_list.repositories.IUserRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceImplSimpleTest {

    @Mock
    private IUserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    private User testUser;
    private final Long USER_ID = 1L;
    private final String USERNAME = "testuser";

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setUserId(USER_ID);
        testUser.setUsername(USERNAME);
    }

    @Test
    void findById_ShouldReturnUserWhenExists() {
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(testUser));
        
        Optional<User> result = userService.findById(USER_ID);
        
        assertTrue(result.isPresent());
        assertEquals(USER_ID, result.get().getUserId());
        verify(userRepository).findById(USER_ID);
    }

    @Test
    void findById_ShouldReturnEmptyWhenNotExists() {
        when(userRepository.findById(USER_ID)).thenReturn(Optional.empty());
        
        Optional<User> result = userService.findById(USER_ID);
        
        assertFalse(result.isPresent());
        verify(userRepository).findById(USER_ID);
    }

    @Test
    void findAll_ShouldReturnListOfUsers() {
        List<User> users = Arrays.asList(testUser);
        when(userRepository.findAll()).thenReturn(users);
        
        List<User> result = userService.findAll();
        
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        verify(userRepository).findAll();
    }

    @Test
    void findUserByUsername_ShouldReturnUserWhenExists() {
        when(userRepository.findUserByUsername(USERNAME)).thenReturn(Optional.of(testUser));
        
        Optional<User> result = userService.findUserByUsername(USERNAME);
        
        assertTrue(result.isPresent());
        assertEquals(USERNAME, result.get().getUsername());
        verify(userRepository).findUserByUsername(USERNAME);
    }

    @Test
    void findUserByUsername_ShouldReturnEmptyWhenNotExists() {
        when(userRepository.findUserByUsername(USERNAME)).thenReturn(Optional.empty());
        
        Optional<User> result = userService.findUserByUsername(USERNAME);
        
        assertFalse(result.isPresent());
        verify(userRepository).findUserByUsername(USERNAME);
    }

    @Test
    void save_ShouldCallRepositorySave() {
        userService.save(testUser);
        
        verify(userRepository).save(testUser);
    }

    @Test
    void update_ShouldCallRepositorySave() {
        userService.update(testUser);
        
        verify(userRepository).save(testUser);
    }

    @Test
    void delete_ShouldCallRepositoryDelete() {
        userService.delete(testUser);
        
        verify(userRepository).delete(testUser);
    }
}