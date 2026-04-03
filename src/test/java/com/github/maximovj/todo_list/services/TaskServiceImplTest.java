package com.github.maximovj.todo_list.services;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import com.github.maximovj.todo_list.entities.Task;
import com.github.maximovj.todo_list.entities.User;
import com.github.maximovj.todo_list.repositories.ITaskRepository;

@ExtendWith(MockitoExtension.class)
class TaskServiceImplTest {

    @Mock
    private ITaskRepository taskRepository;

    @InjectMocks
    private TaskServiceImpl taskService;

    private Task testTask;
    private User testUser;
    private final Long TASK_ID = 1L;
    private final String TASK_NAME = "Test Task";

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setUserId(1L);
        testUser.setUsername("testuser");

        testTask = new Task();
        testTask.setTaskId(TASK_ID);
        testTask.setName(TASK_NAME);
        testTask.setDescription("Test Description");
        testTask.setUser(testUser);
    }

    // ==================== TESTS PARA FIND ALL ====================

    @Test
    void findAll_ShouldReturnListOfTasks() {
        // Arrange
        List<Task> expectedTasks = Arrays.asList(testTask);
        when(taskRepository.findAll()).thenReturn(expectedTasks);

        // Act
        List<Task> actualTasks = taskService.findAll();

        // Assert
        assertNotNull(actualTasks);
        assertEquals(1, actualTasks.size());
        assertEquals(TASK_NAME, actualTasks.get(0).getName());
        verify(taskRepository, times(1)).findAll();
    }

    @Test
    void findAll_WhenNoTasks_ShouldReturnEmptyList() {
        // Arrange
        when(taskRepository.findAll()).thenReturn(Arrays.asList());

        // Act
        List<Task> actualTasks = taskService.findAll();

        // Assert
        assertNotNull(actualTasks);
        assertTrue(actualTasks.isEmpty());
        verify(taskRepository, times(1)).findAll();
    }

    // ==================== TESTS PARA FIND BY ID ====================

    @Test
    void findById_WhenTaskExists_ShouldReturnOptionalWithTask() {
        // Arrange
        when(taskRepository.findById(TASK_ID)).thenReturn(Optional.of(testTask));

        // Act
        Optional<Task> result = taskService.findById(TASK_ID);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(TASK_ID, result.get().getTaskId());
        assertEquals(TASK_NAME, result.get().getName());
        verify(taskRepository, times(1)).findById(TASK_ID);
    }

    @Test
    void findById_WhenTaskDoesNotExist_ShouldReturnEmptyOptional() {
        // Arrange
        when(taskRepository.findById(TASK_ID)).thenReturn(Optional.empty());

        // Act
        Optional<Task> result = taskService.findById(TASK_ID);

        // Assert
        assertFalse(result.isPresent());
        verify(taskRepository, times(1)).findById(TASK_ID);
    }

    // ==================== TESTS PARA SAVE ====================

    @Test
    void save_ShouldCallRepositorySave() {
        // Arrange
        when(taskRepository.save(testTask)).thenReturn(testTask);

        // Act
        taskService.save(testTask);

        // Assert
        verify(taskRepository, times(1)).save(testTask);
    }

    @Test
    void save_WithNewTask_ShouldCallRepositorySave() {
        // Arrange
        Task newTask = new Task();
        newTask.setName("New Task");
        when(taskRepository.save(newTask)).thenReturn(newTask);

        // Act
        taskService.save(newTask);

        // Assert
        verify(taskRepository, times(1)).save(newTask);
    }

    // ==================== TESTS PARA UPDATE ====================

    @Test
    void update_ShouldCallRepositorySave() {
        // Arrange
        when(taskRepository.save(testTask)).thenReturn(testTask);

        // Act
        taskService.update(testTask);

        // Assert
        verify(taskRepository, times(1)).save(testTask);
    }

    @Test
    void update_WithModifiedTask_ShouldCallRepositorySave() {
        // Arrange
        testTask.setName("Updated Task Name");
        when(taskRepository.save(testTask)).thenReturn(testTask);

        // Act
        taskService.update(testTask);

        // Assert
        verify(taskRepository, times(1)).save(testTask);
    }

    // ==================== TESTS PARA DELETE ====================

    @Test
    void delete_ShouldCallRepositoryDelete() {
        // Act
        taskService.delete(testTask);

        // Assert
        verify(taskRepository, times(1)).delete(testTask);
    }

    // ==================== TESTS PARA FILTER WITH SPECIFICATION ====================

    @Test
    void filterWithSpecification_ShouldReturnPageOfTasks() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<Task> expectedPage = new PageImpl<>(Arrays.asList(testTask), pageable, 1);
        
        @SuppressWarnings("unchecked")
        Specification<Task> spec = mock(Specification.class);
        
        when(taskRepository.findAll(spec, pageable)).thenReturn(expectedPage);

        // Act
        Page<Task> result = taskService.filterWithSpecification(spec, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(TASK_NAME, result.getContent().get(0).getName());
        verify(taskRepository, times(1)).findAll(spec, pageable);
    }

    @Test
    void filterWithSpecification_WithNoResults_ShouldReturnEmptyPage() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<Task> expectedPage = new PageImpl<>(Arrays.asList(), pageable, 0);
        
        @SuppressWarnings("unchecked")
        Specification<Task> spec = mock(Specification.class);
        
        when(taskRepository.findAll(spec, pageable)).thenReturn(expectedPage);

        // Act
        Page<Task> result = taskService.filterWithSpecification(spec, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(0, result.getTotalElements());
        assertTrue(result.getContent().isEmpty());
        verify(taskRepository, times(1)).findAll(spec, pageable);
    }

    // ==================== TESTS DE INTEGRACIÓN PARCIAL ====================

    @Test
    void saveAndFindById_ShouldWorkTogether() {
        // Arrange
        when(taskRepository.save(testTask)).thenReturn(testTask);
        when(taskRepository.findById(TASK_ID)).thenReturn(Optional.of(testTask));

        // Act
        taskService.save(testTask);
        Optional<Task> foundTask = taskService.findById(TASK_ID);

        // Assert
        assertTrue(foundTask.isPresent());
        assertEquals(TASK_ID, foundTask.get().getTaskId());
        verify(taskRepository, times(1)).save(testTask);
        verify(taskRepository, times(1)).findById(TASK_ID);
    }

    @Test
    void delete_ShouldRemoveTask() {
        // Arrange
        when(taskRepository.findById(TASK_ID)).thenReturn(Optional.of(testTask));
        
        // Act
        Optional<Task> taskBeforeDelete = taskService.findById(TASK_ID);
        taskService.delete(taskBeforeDelete.get());
        
        // Simular que después de eliminar ya no existe
        when(taskRepository.findById(TASK_ID)).thenReturn(Optional.empty());
        Optional<Task> taskAfterDelete = taskService.findById(TASK_ID);

        // Assert
        assertTrue(taskBeforeDelete.isPresent());
        assertFalse(taskAfterDelete.isPresent());
        verify(taskRepository, times(2)).findById(TASK_ID);
        verify(taskRepository, times(1)).delete(testTask);
    }
}