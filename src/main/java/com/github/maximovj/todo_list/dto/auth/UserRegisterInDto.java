package com.github.maximovj.todo_list.dto.auth;

import com.github.maximovj.todo_list.entities.User.RoleType;
import com.github.maximovj.todo_list.utils.validators.PasswordMatches;
import com.github.maximovj.todo_list.utils.validators.ValidEnum;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@PasswordMatches
public class UserRegisterInDto {

   @NotBlank(message = "El name es obligatorio")
   @Size(min = 3, max = 50, message = "El name debe tener entre 3 y 50 caracteres")
   @Pattern(
      regexp = "^(?! )[\\p{L} .'-]+(?<! )$",
      message = "El name contiene caracteres inválidos"
   )
   private String name;

   @NotBlank(message = "El username es obligatorio")
   @Size(min = 3, max = 50, message = "El username debe tener entre 3 y 50 caracteres")
   @Pattern(
      regexp = "^[a-zA-Z0-9_.@#'-]+$",
      message = "El username solo puede contener letras, números y símbolos (._@#'-)"
   )
   private String username;
   
   @NotBlank(message = "El email es obligatorio")
   @Email
   private String email;

   @NotBlank(message = "El password es obligatorio")
   @Size(min = 6, max = 30, message = "El password debe tener entre 6 y 30 caracteres")
   private String password;

   @NotBlank(message = "El confirm_password es obligatorio")
   @Size(min = 6, max = 30, message = "El confirm_password debe tener entre 6 y 30 caracteres")
   private String confirm_password;

   @NotBlank(message = "El role es obligatorio")
   @ValidEnum(enumClass = RoleType.class, message = "El role debe ser uno de los valores permitidos")
   private String role;

}
