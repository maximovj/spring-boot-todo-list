package com.github.maximovj.todo_list.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;

@CrossOrigin("*")
@Controller
public class HomeController {

    @GetMapping("/")
    public String getMethodName() {
        // Se redirige hacia la documentación de la API
        // al acceder a la ruta raíz
        return "redirect:/swagger-ui.html";
    }

}
