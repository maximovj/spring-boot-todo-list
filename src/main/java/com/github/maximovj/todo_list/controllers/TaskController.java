package com.github.maximovj.todo_list.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.github.maximovj.todo_list.dto.api_response.ApiResponse;
import com.github.maximovj.todo_list.dto.task.TaskCreateInDto;
import com.github.maximovj.todo_list.dto.task.TaskFilterInDto;
import com.github.maximovj.todo_list.dto.task.TaskUpdateInDto;
import com.github.maximovj.todo_list.entities.Task;
import com.github.maximovj.todo_list.entities.User;
import com.github.maximovj.todo_list.entities.Task.StatusType;
import com.github.maximovj.todo_list.repositories.specification.TaskSpecBuilder;
import com.github.maximovj.todo_list.services.ITaskService;
import com.github.maximovj.todo_list.services.IUserService;
import com.github.maximovj.todo_list.utils.mappers.TaskMapper;
import org.springframework.lang.NonNull;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Tag(name = "Tasks", description = "Endpoint para Gestión de tareas 🔐 **PROTEGIDOS** ")
@CrossOrigin("*")
@RestController
@RequestMapping("/api/v1/tasks")
@Slf4j
public class TaskController {

    @Autowired
    private ITaskService _Service;

    @Autowired
    private IUserService _IUserService;

    @GetMapping()
    @PreAuthorize("hasRole('USER') || hasRole('ADMIN')")
    public ResponseEntity<?> findAll(
        @NonNull HttpServletRequest svlRequest,
        @RequestParam(defaultValue = "0") Integer page,
        @RequestParam(defaultValue = "10") Integer size,
        @Validated @ModelAttribute TaskFilterInDto request
    ) {
        String jwtAuthUsername = (String) svlRequest.getAttribute("jwt.auth.Username");
        String jwtAuthRole = (String) svlRequest.getAttribute("jwt.auth.Role");
        log.info(" JwtAuth: {} - {}", jwtAuthUsername, jwtAuthRole);

        ApiResponse<Task> response = new ApiResponse<>();
        Specification<Task> spec = null;
        if(jwtAuthRole.contains("USER")) {
            // Páginación y Filtro para las tareas (solo del usuario autenticado por JWT)
            spec = new TaskSpecBuilder()
            .name(request.getName())
            .username(jwtAuthUsername)
            .description(request.getDescription())
            .status(request.getStatus())
            .build();
        } else {
            // Páginación y Filtro para las tareas (todos las tareas)
            spec = new TaskSpecBuilder()
            .name(request.getName())
            .description(request.getDescription())
            .status(request.getStatus())
            .build();
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        return response.okPage("Lista de tareas", _Service.filterWithSpecification(spec, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@NonNull HttpServletRequest svlRequest, @PathVariable Long id) {
        String jwtAuthUsername = (String) svlRequest.getAttribute("jwt.auth.Username");
        String jwtAuthRole = (String) svlRequest.getAttribute("jwt.auth.Role");
        log.info(" JwtAuth: {} - {}", jwtAuthUsername, jwtAuthRole);

        var optTask = _Service.findById(id);

        if(optTask.isEmpty())
            return ApiResponse.notFound("Tarea no encontrada", null);

        if(jwtAuthRole.contains("USER")) {
            var task = optTask.get();
            // Si la tarea consultada no le pertece al usuario autenticado por JWT
            if(!task.getUser().getUsername().equals(jwtAuthUsername)) {
                throw new AccessDeniedException("No puedes ver tareas de otros usuarios");
            }
        }

        return ApiResponse.ok("Tarea actualizada correctamente", optTask.get());
    }

    @PostMapping()
    public ResponseEntity<?> postMethodName(@NonNull HttpServletRequest svlRequest, @Valid @RequestBody TaskCreateInDto request) {
        String jwtAuthUsername = (String) svlRequest.getAttribute("jwt.auth.Username");
        String jwtAuthRole = (String) svlRequest.getAttribute("jwt.auth.Role");
        log.info(" JwtAuth: {} - {}", jwtAuthUsername, jwtAuthRole);
        
        Task task = TaskMapper.fromRequest(request);

        // Vincular la tarea con el usuario autenticado
        User jwtAuthUser = _IUserService.findUserByUsername(jwtAuthUsername).orElseThrow();
        if(jwtAuthUser != null)
            task.setUser(jwtAuthUser);

        _Service.save(task);
        return ApiResponse.created("Tarea creada correctamente", request);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> patchMethodName(
        @NonNull HttpServletRequest svlRequest,
        @PathVariable Long id, 
        @Valid @RequestBody TaskUpdateInDto dto) {
        String jwtAuthUsername = (String) svlRequest.getAttribute("jwt.auth.Username");
        String jwtAuthRole = (String) svlRequest.getAttribute("jwt.auth.Role");

        var optTask = _Service.findById(id);

        if(optTask.isEmpty())
            return ApiResponse.notFound("Tarea no encontrada", null);

        Task task = optTask.get();
        if(jwtAuthRole.contains("USER")) {
            // Si la tarea consultada no le pertece al usuario autenticado por JWT
            if(!task.getUser().getUsername().equals(jwtAuthUsername)) {
                throw new AccessDeniedException("No puedes actualizar tareas de otros usuarios");
            }
        }

        TaskMapper.updateFromRequest(task, dto);
        _Service.update(task);
        return ApiResponse.noContent("Tarea actualizada correctamente", null);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMethodName(@NonNull HttpServletRequest svlRequest, @PathVariable Long id) {
        String jwtAuthUsername = (String) svlRequest.getAttribute("jwt.auth.Username");
        String jwtAuthRole = (String) svlRequest.getAttribute("jwt.auth.Role");

        var optTask = _Service.findById(id);
        if(optTask.isEmpty())
            return ApiResponse.notFound("Tarea no encontrada", null);

        Task task = optTask.get();
        if(jwtAuthRole.contains("USER")) {
            task = optTask.get();
            // Si la tarea consultada no le pertece al usuario autenticado por JWT
            if(!task.getUser().getUsername().equals(jwtAuthUsername)) {
                throw new AccessDeniedException("No puedes eliminar tareas de otros usuarios");
            }
        }
        
        _Service.delete(task);
        return ApiResponse.noContent("Tarea eliminada correctamente", null);
    }

}