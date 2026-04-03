package com.github.maximovj.todo_list.repositories.specification;

import com.github.maximovj.todo_list.entities.Task;

public class TaskSpecBuilder extends BaseSpecification<Task> {

    // Filtrar por name
    public TaskSpecBuilder name(String name){
        if(name != null && !name.isBlank()) {
            super.spec = super.spec.and(likeIgnoreCase("name", name));
        }
        return this;
    }

    // Filtrar por description
    public TaskSpecBuilder description(String description){
        if(description != null && !description.isBlank()) {
            super.spec = super.spec.and(likeIgnoreCase("description", description));
        }
        return this;
    }

    // Filtrar por status
    public TaskSpecBuilder status(String status){
        if(status != null && !status.isBlank()) {
            super.spec = super.spec.and(likeIgnoreCase("status", status));
        }
        return this;
    }

    // Filtrar por username
    public TaskSpecBuilder username(String username){
        if(username != null && !username.isBlank()) {
            super.spec = super.spec.and((root, query, cb) -> 
                cb.equal(root.get("user").get("username"), username)
            );
        }
        return this;
    }

}
