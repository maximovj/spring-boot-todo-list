package com.github.maximovj.todo_list.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.github.maximovj.todo_list.entities.Task;
import com.github.maximovj.todo_list.repositories.ITaskRepository;

@Service
public class TaskServiceImpl implements ITaskService {

    @Autowired
    ITaskRepository _Repository;

    @Override
    public List<Task> findAll() {
        return _Repository.findAll();
    }

    @Override
    public Optional<Task> findById(Long id) {
        return _Repository.findById(id);
    }

    @Override
    public void save(Task task) {
        _Repository.save(task);
    }

    @Override
    public void update(Task task) {
        _Repository.save(task);
    }

    @Override
    public void delete(Task task) {
        _Repository.delete(task);
    }

    @Override
    public Page<Task> filterWithSpecification(Specification<Task> spec, Pageable pageable) {
        return _Repository.findAll(spec, pageable);
    }

}
