package com.github.maximovj.todo_list.services;

import java.util.List;
import java.util.Optional;

import com.github.maximovj.todo_list.entities.User;

public interface IUserService {

    public List<User> findAll();

    public Optional<User> findUserByUsername(String username);

    public Optional<User> findById(Long id);

    public void save(User user);

    public void update(User user);

    public void delete(User user);

}
