package com.github.maximovj.todo_list.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserLonginInDto {
    
    @NotBlank(message = "El username es obligatorio")
    @Size(min = 3, max = 50, message = "El username debe tener entre 3 y 50 caracteres")
    @Pattern(
        regexp = "^[a-zA-Z0-9_.@#'-]+$",
        message = "El username solo puede contener letras, números y símbolos (._@#'-)"
    )
    private String username;
    
    @NotBlank(message = "El password es obligatorio")
    @Size(min = 6, max = 30, message = "El password debe tener entre 6 y 30 caracteres")
    private String password;

}