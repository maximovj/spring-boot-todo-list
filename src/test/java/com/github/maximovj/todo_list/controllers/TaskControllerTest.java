package com.github.maximovj.todo_list.controllers;

import com.github.maximovj.todo_list.dto.api_response.ApiResponse;
import com.github.maximovj.todo_list.dto.task.TaskCreateInDto;
import com.github.maximovj.todo_list.dto.task.TaskFilterInDto;
import com.github.maximovj.todo_list.dto.task.TaskUpdateInDto;
import com.github.maximovj.todo_list.entities.Task;
import com.github.maximovj.todo_list.entities.User;
import com.github.maximovj.todo_list.entities.User.RoleType;
import com.github.maximovj.todo_list.repositories.specification.TaskSpecBuilder;
import com.github.maximovj.todo_list.services.ITaskService;
import com.github.maximovj.todo_list.services.IUserService;
import com.github.maximovj.todo_list.utils.mappers.TaskMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskControllerTest {

    @Mock
    private ITaskService taskService;

    @Mock
    private IUserService userService;

    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private TaskController taskController;

    private User testUser;
    private Task testTask;
    private final String USERNAME = "testuser";
    private final String ROLE_USER = "USER";
    private final Long TASK_ID = 1L;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setUserId(1L);
        testUser.setUsername(USERNAME);
        testUser.setRole(RoleType.USER);

        testTask = new Task();
        testTask.setTaskId(TASK_ID);
        testTask.setName("Test Task");
        testTask.setDescription("Test Description");
        testTask.setUser(testUser);
    }

    @Test
    void findAll_AsUser_ShouldReturnFilteredTasks() {
        // Arrange
        when(request.getAttribute("jwt.auth.Username")).thenReturn(USERNAME);
        when(request.getAttribute("jwt.auth.Role")).thenReturn(ROLE_USER);

        TaskFilterInDto filter = new TaskFilterInDto();
        filter.setName("Test");
        filter.setStatus(Task.StatusType.PENDING.name());

        Page<Task> mockPage = new PageImpl<>(List.of(testTask));
        
        when(taskService.filterWithSpecification(any(Specification.class), any(Pageable.class)))
            .thenReturn(mockPage);

        // Act
        ResponseEntity<?> response = taskController.findAll(request, 0, 10, filter);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(taskService, times(1)).filterWithSpecification(any(Specification.class), any(Pageable.class));
    }

    @Test
    void findAll_AsAdmin_ShouldReturnAllTasks() {
        // Arrange
        when(request.getAttribute("jwt.auth.Username")).thenReturn("admin");
        when(request.getAttribute("jwt.auth.Role")).thenReturn("ADMIN");

        TaskFilterInDto filter = new TaskFilterInDto();
        Page<Task> mockPage = new PageImpl<>(List.of(testTask));
        
        when(taskService.filterWithSpecification(any(Specification.class), any(Pageable.class)))
            .thenReturn(mockPage);

        // Act
        ResponseEntity<?> response = taskController.findAll(request, 0, 10, filter);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(taskService, times(1)).filterWithSpecification(any(Specification.class), any(Pageable.class));
    }

    @Test
    void findById_WhenTaskExistsAndUserOwnsIt_ShouldReturnTask() {
        // Arrange
        when(request.getAttribute("jwt.auth.Username")).thenReturn(USERNAME);
        when(request.getAttribute("jwt.auth.Role")).thenReturn(ROLE_USER);
        when(taskService.findById(TASK_ID)).thenReturn(Optional.of(testTask));

        // Act
        ResponseEntity<?> response = taskController.findById(request, TASK_ID);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(taskService, times(1)).findById(TASK_ID);
    }

    @Test
    void findById_WhenTaskExistsButUserDoesNotOwnIt_ShouldThrowAccessDenied() {
        // Arrange
        User otherUser = new User();
        otherUser.setUsername("otheruser");
        testTask.setUser(otherUser);

        when(request.getAttribute("jwt.auth.Username")).thenReturn(USERNAME);
        when(request.getAttribute("jwt.auth.Role")).thenReturn(ROLE_USER);
        when(taskService.findById(TASK_ID)).thenReturn(Optional.of(testTask));

        // Act & Assert
        assertThrows(AccessDeniedException.class, () -> {
            taskController.findById(request, TASK_ID);
        });
    }

    @Test
    void findById_WhenTaskDoesNotExist_ShouldReturnNotFound() {
        // Arrange
        when(request.getAttribute("jwt.auth.Username")).thenReturn(USERNAME);
        when(request.getAttribute("jwt.auth.Role")).thenReturn(ROLE_USER);
        when(taskService.findById(TASK_ID)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<?> response = taskController.findById(request, TASK_ID);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void createTask_ShouldSaveAndReturnCreated() {
        // Arrange
        TaskCreateInDto createDto = new TaskCreateInDto();
        createDto.setName("New Task");
        createDto.setDescription("New Description");

        when(request.getAttribute("jwt.auth.Username")).thenReturn(USERNAME);
        when(request.getAttribute("jwt.auth.Role")).thenReturn(ROLE_USER);
        when(userService.findUserByUsername(USERNAME)).thenReturn(Optional.of(testUser));
        
        try (MockedStatic<TaskMapper> mockedMapper = mockStatic(TaskMapper.class)) {
            mockedMapper.when(() -> TaskMapper.fromRequest(createDto)).thenReturn(testTask);
            
            // Act
            ResponseEntity<?> response = taskController.postMethodName(request, createDto);

            // Assert
            assertEquals(HttpStatus.CREATED, response.getStatusCode());
            verify(taskService, times(1)).save(testTask);
            verify(userService, times(1)).findUserByUsername(USERNAME);
        }
    }

    @Test
    void updateTask_WhenUserOwnsTask_ShouldUpdateAndReturnNoContent() {
        // Arrange
        TaskUpdateInDto updateDto = new TaskUpdateInDto();
        updateDto.setName("Updated Task");

        when(request.getAttribute("jwt.auth.Username")).thenReturn(USERNAME);
        when(request.getAttribute("jwt.auth.Role")).thenReturn(ROLE_USER);
        when(taskService.findById(TASK_ID)).thenReturn(Optional.of(testTask));
        
        try (MockedStatic<TaskMapper> mockedMapper = mockStatic(TaskMapper.class)) {
            // ✅ CORRECCIÓN: Para métodos void usar doNothing()
            mockedMapper.when(() -> TaskMapper.updateFromRequest(testTask, updateDto))
                    .thenAnswer(invocation -> null);
            
            // Act
            ResponseEntity<?> response = taskController.patchMethodName(request, TASK_ID, updateDto);

            // Assert
            assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
            verify(taskService, times(1)).update(testTask);
            // Verificar que se llamó al mapper
            mockedMapper.verify(() -> TaskMapper.updateFromRequest(testTask, updateDto), times(1));
        }
    }

    @Test
    void updateTask_WhenUserDoesNotOwnTask_ShouldThrowAccessDenied() {
        // Arrange
        User otherUser = new User();
        otherUser.setUsername("otheruser");
        testTask.setUser(otherUser);

        TaskUpdateInDto updateDto = new TaskUpdateInDto();

        when(request.getAttribute("jwt.auth.Username")).thenReturn(USERNAME);
        when(request.getAttribute("jwt.auth.Role")).thenReturn(ROLE_USER);
        when(taskService.findById(TASK_ID)).thenReturn(Optional.of(testTask));

        // Act & Assert
        assertThrows(AccessDeniedException.class, () -> {
            taskController.patchMethodName(request, TASK_ID, updateDto);
        });
    }

    @Test
    void updateTask_WhenTaskDoesNotExist_ShouldReturnNotFound() {
        // Arrange
        TaskUpdateInDto updateDto = new TaskUpdateInDto();

        when(request.getAttribute("jwt.auth.Username")).thenReturn(USERNAME);
        when(request.getAttribute("jwt.auth.Role")).thenReturn(ROLE_USER);
        when(taskService.findById(TASK_ID)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<?> response = taskController.patchMethodName(request, TASK_ID, updateDto);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void deleteTask_WhenUserOwnsTask_ShouldDeleteAndReturnNoContent() {
        // Arrange
        when(request.getAttribute("jwt.auth.Username")).thenReturn(USERNAME);
        when(request.getAttribute("jwt.auth.Role")).thenReturn(ROLE_USER);
        when(taskService.findById(TASK_ID)).thenReturn(Optional.of(testTask));

        // Act
        ResponseEntity<?> response = taskController.deleteMethodName(request, TASK_ID);

        // Assert
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(taskService, times(1)).delete(testTask);
    }

    @Test
    void deleteTask_WhenUserDoesNotOwnTask_ShouldThrowAccessDenied() {
        // Arrange
        User otherUser = new User();
        otherUser.setUsername("otheruser");
        testTask.setUser(otherUser);

        when(request.getAttribute("jwt.auth.Username")).thenReturn(USERNAME);
        when(request.getAttribute("jwt.auth.Role")).thenReturn(ROLE_USER);
        when(taskService.findById(TASK_ID)).thenReturn(Optional.of(testTask));

        // Act & Assert
        assertThrows(AccessDeniedException.class, () -> {
            taskController.deleteMethodName(request, TASK_ID);
        });
    }

    @Test
    void deleteTask_WhenTaskDoesNotExist_ShouldReturnNotFound() {
        // Arrange
        when(request.getAttribute("jwt.auth.Username")).thenReturn(USERNAME);
        when(request.getAttribute("jwt.auth.Role")).thenReturn(ROLE_USER);
        when(taskService.findById(TASK_ID)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<?> response = taskController.deleteMethodName(request, TASK_ID);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(taskService, never()).delete(any());
    }

    @Test
    void findById_AsAdmin_ShouldReturnTaskEvenIfNotOwned() {
        // Arrange
        User otherUser = new User();
        otherUser.setUsername("otheruser");
        testTask.setUser(otherUser);

        when(request.getAttribute("jwt.auth.Username")).thenReturn("admin");
        when(request.getAttribute("jwt.auth.Role")).thenReturn("ADMIN");
        when(taskService.findById(TASK_ID)).thenReturn(Optional.of(testTask));

        // Act
        ResponseEntity<?> response = taskController.findById(request, TASK_ID);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(taskService, times(1)).findById(TASK_ID);
    }
}