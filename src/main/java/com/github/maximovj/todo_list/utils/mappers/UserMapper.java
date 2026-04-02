package com.github.maximovj.todo_list.utils.mappers;


import org.springframework.security.crypto.password.PasswordEncoder;

import com.github.maximovj.todo_list.dto.auth.UserRegisterInDto;
import com.github.maximovj.todo_list.entities.User;
import com.github.maximovj.todo_list.entities.User.RoleType;

public class UserMapper {

    public static User fromRequest(UserRegisterInDto dto, PasswordEncoder passwordEncoder) {
        User user = new User();
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setRole(RoleType.valueOf(dto.getRole().toUpperCase()));
        user.setUsername(dto.getUsername());
        user.setEnabled(true);
        user.setPassword(passwordEncoder.encode(dto.getConfirm_password().trim()));
        return user;
    }

}
