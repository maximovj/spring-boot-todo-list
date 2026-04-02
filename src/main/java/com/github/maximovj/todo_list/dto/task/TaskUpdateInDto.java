package com.github.maximovj.todo_list.dto.task;

import com.github.maximovj.todo_list.entities.Task.StatusType;
import com.github.maximovj.todo_list.utils.validators.ValidEnum;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TaskUpdateInDto {

    private String name;

    private String description;
    
    @ValidEnum(enumClass = StatusType.class, message = "El estate debe ser uno de los valores permitidos")
    private String status;

}
