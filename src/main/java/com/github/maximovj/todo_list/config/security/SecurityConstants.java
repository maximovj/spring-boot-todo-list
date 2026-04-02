package com.github.maximovj.todo_list.config.security;

public interface SecurityConstants {

    public String[] PUBLIC_PATHS = {
        "/",
        "/api-docs/**",
        "/swagger-ui/**",
        "/swagger-ui.html",
        "/api/v1/auth/register",
        "/api/v1/auth/login",
    };
    
}