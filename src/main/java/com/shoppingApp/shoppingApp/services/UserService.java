package com.shoppingApp.shoppingApp.services;

import com.shoppingApp.shoppingApp.entities.User;

import java.util.List;

public interface UserService {
    User registerUser(User user);

    User loginUser(String email, String password);

    User getUserById(Long id);

    List<User> getAllUsers();

    User updateUser(User user);

    boolean deleteUser(Long id);
}
