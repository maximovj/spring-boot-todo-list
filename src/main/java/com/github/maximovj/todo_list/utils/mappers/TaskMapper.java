package com.github.maximovj.todo_list.utils.mappers;


import com.github.maximovj.todo_list.dto.task.TaskCreateInDto;
import com.github.maximovj.todo_list.dto.task.TaskUpdateInDto;
import com.github.maximovj.todo_list.entities.Task;
import com.github.maximovj.todo_list.entities.Task.StatusType;

public class TaskMapper {

    public static Task fromRequest(TaskCreateInDto dto) {
        Task task = new Task();
        task.setName(dto.getName());
        task.setDescription(dto.getDescription());
        task.setStatus(getStatusType(dto.getStatus()));
        return task;
    }

    public static void updateFromRequest(Task task, TaskUpdateInDto dto) {
        if(dto.getDescription() != null) 
            task.setDescription(dto.getDescription());
        if(dto.getName() != null)
            task.setName(dto.getName());
        if(dto.getStatus() != null) 
            task.setStatus(getStatusType(dto.getStatus()));
    }

    public static StatusType getStatusType (String statusType) {
        return StatusType.valueOf(statusType.trim().toUpperCase());
    }

}
