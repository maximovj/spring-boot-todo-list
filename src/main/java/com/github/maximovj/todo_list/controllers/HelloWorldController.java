package com.github.maximovj.todo_list.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Tag(name="HelloWorld", description = "Endpoint de pruebas de Swagger/OpenAPI (introducción) 🔐 **PROTEGIDOS** ")
@CrossOrigin("*")
@RestController
@RequestMapping("/api/v1/hello-world")
public class HelloWorldController {

    @GetMapping()
    public String getMethodName() {
    return "Hola mundo";
    }

    @PutMapping("/{id}")
    public String putMethodName(
        @PathVariable String id, 
        @RequestBody String entity) {
        //TODO: process PUT request
        return entity;
    }

    @PostMapping()
    public String postMethodName(@RequestBody String entity) {
        //TODO: process POST request
        return entity;
    }

    @PatchMapping("/{id}")
    public String patchMethodName(
        @PathVariable String id, 
        @RequestBody String entity) {
        //TODO: process PUT request
        return entity;
    }

    @DeleteMapping
    public boolean deleteMethodName() {
        return true;
    }

}