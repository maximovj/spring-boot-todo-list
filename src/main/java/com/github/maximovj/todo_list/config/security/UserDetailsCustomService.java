package com.github.maximovj.todo_list.config.security;

import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.github.maximovj.todo_list.entities.User;
import com.github.maximovj.todo_list.repositories.IUserRepository;

@Service
public class UserDetailsCustomService implements UserDetailsService {

    @Autowired
    IUserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) {
        User usuario = this.userRepository.findUserByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("Usuario no encotrado"));

        
        return  org.springframework.security.core.userdetails.User.builder()
            .username(usuario.getUsername())
            .password(usuario.getPassword())
            .roles(usuario.getRole().toString())
            .disabled(!usuario.isEnabled())
            .build();
    }
    
}