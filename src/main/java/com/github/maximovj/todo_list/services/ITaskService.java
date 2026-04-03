package com.github.maximovj.todo_list.services;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import com.github.maximovj.todo_list.entities.Task;

public interface ITaskService {

    List<Task> findAll();
    
    Page<Task> filterWithSpecification(Specification<Task> spec, Pageable pageable);

    Optional<Task> findById(Long id);

    void save(Task task);
    
    void update(Task task);

    void delete(Task task);

}
