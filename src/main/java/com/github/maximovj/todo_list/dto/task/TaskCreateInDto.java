package com.github.maximovj.todo_list.dto.task;

import com.github.maximovj.todo_list.entities.Task.StatusType;
import com.github.maximovj.todo_list.utils.validators.ValidEnum;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TaskCreateInDto {

    @NotBlank(message = "El name es obligatorio")
    @Size(min = 3, max = 50, message = "El name debe tener entre 3 y 50 caracteres")
    private String name;

    @NotBlank(message = "El description es obligatorio")
    private String description;
    
    @NotBlank(message = "El role es obligatorio")
    @ValidEnum(enumClass = StatusType.class, message = "El estate debe ser uno de los valores permitidos")
    private String status;

}
