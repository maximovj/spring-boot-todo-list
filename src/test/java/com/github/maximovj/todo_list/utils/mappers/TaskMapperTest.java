package com.github.maximovj.todo_list.utils.mappers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.github.maximovj.todo_list.dto.task.TaskCreateInDto;
import com.github.maximovj.todo_list.dto.task.TaskUpdateInDto;
import com.github.maximovj.todo_list.entities.Task;
import com.github.maximovj.todo_list.entities.Task.StatusType;

public class TaskMapperTest {
    
    @Test
    void fromRequest_ShouldMapDtoToTask() {
        TaskCreateInDto dto = new TaskCreateInDto();
        dto.setName("Task");
        dto.setDescription("Desc");
        dto.setStatus("PENDING");

        Task task = TaskMapper.fromRequest(dto);

        assertEquals("Task", task.getName());
        assertEquals("Desc", task.getDescription());
        assertEquals(StatusType.PENDING, task.getStatus());
    }

    @Test
    void updateFromRequest_ShouldUpdateTaskFields() {
        Task task = new Task();
        task.setName("Original");
        task.setDescription("Original");
        task.setStatus(StatusType.PENDING);
        
        TaskUpdateInDto dto = new TaskUpdateInDto();
        dto.setName("Updated");
        dto.setDescription("Updated");
        dto.setStatus("COMPLETED");

        TaskMapper.updateFromRequest(task, dto);

        assertEquals("Updated", task.getName());
        assertEquals("Updated", task.getName());
        assertEquals(StatusType.COMPLETED, task.getStatus());
    }

    @Test
    void updateFromRequest_WithNullFields_ShouldNotUpdate() {
        Task task = new Task();
        task.setName("Original");
        
        TaskUpdateInDto dto = new TaskUpdateInDto();
        dto.setName(null);

        TaskMapper.updateFromRequest(task, dto);

        assertEquals("Original", task.getName());
    }

    @Test
    void getStatusType_ShouldConvertToEnum() {
        assertEquals(StatusType.PENDING, TaskMapper.getStatusType("PENDING"));
        assertEquals(StatusType.PENDING, TaskMapper.getStatusType("pending"));
        assertEquals(StatusType.IN_PROGRESS, TaskMapper.getStatusType("IN_PROGRESS"));
        assertEquals(StatusType.COMPLETED, TaskMapper.getStatusType("COMPLETED"));
    }

    @Test
    void getStatusType_WithInvalidStatus_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            TaskMapper.getStatusType("INVALID");
        });
    }

}
