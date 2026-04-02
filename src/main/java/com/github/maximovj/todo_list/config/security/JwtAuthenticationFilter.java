package com.github.maximovj.todo_list.config.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.maximovj.todo_list.dto.api_response.ApiErrorDto;
import com.github.maximovj.todo_list.dto.api_response.ApiResponseError;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final AntPathMatcher pathMatcher = new AntPathMatcher();
    
    @Autowired
    private JwtService servicioJwt;

    @Autowired
    private UserDetailsCustomService userDetails;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        
        return Arrays.stream(SecurityConstants.PUBLIC_PATHS)
            .anyMatch(patron -> pathMatcher.match(patron, path));
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");
        
        log.debug("Procesando petición: {} {}", request.getMethod(), request.getServletPath());

        // Si no hay token, continuar sin autenticar
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.debug("No se encontró token Bearer");
            filterChain.doFilter(request, response);
            return;
        }

        final String jwt = authHeader.substring(7);
        String username = null;

        try {
            username = servicioJwt.extractUsername(jwt);
            log.debug("Usuario extraído del token: {}", username);
        } catch (ExpiredJwtException e) {
            log.warn("Token expirado para el usuario: {}", e.getClaims().getSubject());
            buildErrorToken(response, HttpStatus.UNAUTHORIZED, "Token expirado", e.getMessage());
            return;
        } catch (JwtException e) {
            log.warn("Token inválido: {}", e.getMessage());
            buildErrorToken(response, HttpStatus.UNAUTHORIZED, "Token inválido", e.getMessage());
            return;
        }

        // Si el usuario es válido y no está autenticado
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                UserDetails detallesUsuario = userDetails.loadUserByUsername(username);
                
                if (servicioJwt.isValidToken(jwt, detallesUsuario)) {
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    detallesUsuario,
                                    null,
                                    detallesUsuario.getAuthorities()
                            );
                    
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    request.setAttribute("jwt.auth.Username", detallesUsuario.getUsername());
                    request.setAttribute("jwt.auth.Role", detallesUsuario.getAuthorities().stream().findFirst().orElse(null).getAuthority());
                    
                    log.info("Usuario autenticado exitosamente: {}", username);
                } else {
                    log.warn("Token inválido para el usuario: {}", username);
                }
            } catch (UsernameNotFoundException e) {
                log.error("Usuario no encontrado: {}", username);
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("{\"error\":\"Usuario no encontrado\"}");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private void buildErrorToken(HttpServletResponse response, 
                                   HttpStatus status, 
                                   String mensaje, 
                                   String causa) throws IOException {
        
        response.setStatus(status.value());
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        List<ApiErrorDto> errores = new ArrayList<>();
        errores.add(new ApiErrorDto("error", mensaje));
        errores.add(new ApiErrorDto("cause", causa));
        
        ApiResponseError<?> apiError = new ApiResponseError<>(status, mensaje, errores);
        
        String jsonResponse = objectMapper.writeValueAsString(apiError);
        response.getWriter().write(jsonResponse);
    }

}