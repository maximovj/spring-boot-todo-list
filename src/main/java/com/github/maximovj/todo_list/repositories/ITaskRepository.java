package com.github.maximovj.todo_list.repositories;

import org.springframework.stereotype.Repository;

import com.github.maximovj.todo_list.entities.Task;

@Repository
public interface ITaskRepository extends JpaBaseRepository<Task, Long> {
    
}