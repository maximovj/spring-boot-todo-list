package com.github.maximovj.todo_list.repositories.specification;

import com.github.maximovj.todo_list.entities.Task;
import com.github.maximovj.todo_list.entities.User;
import jakarta.persistence.criteria.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskSpecBuilderTest {

    @Mock
    private Root<Task> root;
    
    @Mock
    private CriteriaQuery<?> query;
    
    @Mock
    private CriteriaBuilder cb;
    
    @Mock
    private Path<Object> path;
    
    @Mock
    private Path<Object> userPath;
    
    @Mock
    private Path<Object> usernamePath;
    
    private TaskSpecBuilder taskSpecBuilder;
    
    @BeforeEach
    void setUp() {
        taskSpecBuilder = new TaskSpecBuilder();
    }
    
    @Test
    void name_WhenNameIsValid_ShouldAddSpecification() {
        // Act
        TaskSpecBuilder result = taskSpecBuilder.name("Test Task");
        
        // Assert
        assertNotNull(result);
        assertNotNull(taskSpecBuilder.build());
    }
    
    @Test
    void description_WhenDescriptionIsValid_ShouldAddSpecification() {
        // Act
        TaskSpecBuilder result = taskSpecBuilder.description("Task description");
        
        // Assert
        assertNotNull(result);
        assertNotNull(taskSpecBuilder.build());
    }
    
    
    @Test
    void status_WhenStatusIsValid_ShouldAddSpecification() {
        // Act
        TaskSpecBuilder result = taskSpecBuilder.status("PENDING");
        
        // Assert
        assertNotNull(result);
        assertNotNull(taskSpecBuilder.build());
    }
    
    @Test
    void username_WhenUsernameIsValid_ShouldAddSpecification() {
        // Act
        TaskSpecBuilder result = taskSpecBuilder.username("john_doe");
        
        // Assert
        assertNotNull(result);
        assertNotNull(taskSpecBuilder.build());
    }
    
    @Test
    void chainedMethods_ShouldBuildCompositeSpecification() {
        // Act
        TaskSpecBuilder result = taskSpecBuilder
            .name("Task")
            .description("Description")
            .status("ACTIVE")
            .username("user123");
        
        // Assert
        assertNotNull(result);
        assertNotNull(taskSpecBuilder.build());
    }
}