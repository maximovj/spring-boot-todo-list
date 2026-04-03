package com.github.maximovj.todo_list.controllers;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.maximovj.todo_list.config.security.JwtService;
import com.github.maximovj.todo_list.config.security.UserDetailsCustomService;
import com.github.maximovj.todo_list.dto.api_response.ApiErrorDto;
import com.github.maximovj.todo_list.dto.api_response.ApiResponse;
import com.github.maximovj.todo_list.dto.auth.UserLonginInDto;
import com.github.maximovj.todo_list.dto.auth.AuthResponse;
import com.github.maximovj.todo_list.dto.auth.UserRegisterInDto;
import com.github.maximovj.todo_list.entities.User;
import com.github.maximovj.todo_list.repositories.IUserRepository;
import com.github.maximovj.todo_list.utils.mappers.UserMapper;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Tag(name="Authentication", description = "Rutas/EndPoints de autenticación ✨ **PUBLICO** ")
@CrossOrigin("*")
@RestController
@RequestMapping("/api/v1/auth")
@Slf4j
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserDetailsCustomService userDetailsCustomService;
    
    @Autowired
    private JwtService jwtService;
    
    @Autowired
    private IUserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody UserLonginInDto dto) {
        // Autententicar el usuario o si no lanza una excepcón BadCredentialsException
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(dto.getUsername(), dto.getPassword())
        );
        
        // Cargar información del usuario
        User user = userRepository.findUserByUsername(dto.getUsername()).orElseThrow();
        UserDetails userDetails = userDetailsCustomService.loadUserByUsername(user.getUsername());
        
        // Gerar toke y token refresh
        String jwtToken = jwtService.generateToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);
        
        return ResponseEntity.ok(new AuthResponse(jwtToken, refreshToken, user.getUsername()));
    }
    
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody UserRegisterInDto dto) {
        // Validar si usernmae está diponible (o no está registrado)
        Optional<User> optUser = userRepository.findUserByUsername(dto.getUsername());
        if(optUser.isPresent()) {
            return ApiResponse.conflict("El usuario ya está registrado", List.of(new ApiErrorDto("username", dto.getUsername())));
        }
       
        User user = UserMapper.fromRequest(dto, passwordEncoder);
        userRepository.save(user);
        return ApiResponse.created("Usuario registrado exitosamente", user);
    }

}
