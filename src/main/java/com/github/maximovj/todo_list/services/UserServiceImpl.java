package com.github.maximovj.todo_list.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.github.maximovj.todo_list.entities.User;
import com.github.maximovj.todo_list.repositories.IUserRepository;

@Service
public class UserServiceImpl  implements IUserService{

    @Autowired
    private IUserRepository _Repository;

    @Override
    public List<User> findAll() {
        return _Repository.findAll();
    }
    
    @Override
    public Optional<User> findById(Long id) {
        return _Repository.findById(id);
    }
    
    @Override
    public void save(User user) {
        _Repository.save(user);
    }
    
    @Override
    public void update(User user) {
        _Repository.save(user);
    }
    
    @Override
    public void delete(User user) {
        _Repository.delete(user);
    }

    @Override
    public Optional<User> findUserByUsername(String username) {
        return _Repository.findUserByUsername(username);
    }

}
