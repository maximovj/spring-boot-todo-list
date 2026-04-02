package com.github.maximovj.todo_list.settings;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            // Información de la API
            .info(new Info()
                .title("TODO-LIST API")
                .version("1.0.0")
                .description("""
                    ## API REST para gestión de tareas
                    
                    Esta API permite realizar operaciones CRUD completas sobre tareas.
                    
                    ### Características principales:
                    - Crear nuevos usuarios
                    - Autenticar usuarios
                    - Crear, Leer, Actualizar y Eliminar tareas
                    
                    ### Cómo probar:
                    1. Usa los endpoints directamente desde esta interfaz
                    2. Haz clic en "Try it out" para probar cada endpoint
                    3. Para endpoints protegidos, usa el botón "Authorize"
                    """)
                .contact(new Contact()
                    .name("Víctor J.")
                    .email("maximovj@outlook.com")
                    .url("https://github.com/maximovj"))
                )
            
            // Servidores (puedes tener múltiples entornos)
            .servers(List.of(
                new Server()
                    .url("http://localhost:8080")
            ))
            
            // Configuración de seguridad (Authorize)
            .components(new Components()
                .addSecuritySchemes("bearer-jwt", new SecurityScheme()
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")
                    .description("""
                        🔐 Autenticación JWT
                        
                        Para autenticarte, sigue estos pasos:
                        1. Llama al endpoint /api/auth/login con tus credenciales
                        2. Copia el token JWT que recibes en la respuesta
                        3. Haz clic en el botón "Authorize" y pega: Bearer [token]
                        
                        Ejemplo: Bearer eyJhbGciOiJIUzI1NiIs...
                        """)
                )
            )
            
            // Aplicar seguridad globalmente
            .addSecurityItem(new SecurityRequirement().addList("bearer-jwt"));
    }
}