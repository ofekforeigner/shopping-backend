package com.shoppingApp.shoppingApp.repositories;

import com.shoppingApp.shoppingApp.entities.User;

import java.util.List;

public interface UserRepository {
    User createUser(User user);

    User getUserById(Long id);

    User getUserByEmail(String email);

    List<User> getAllUsers();

    User updateUser(User user);

    boolean deleteUser(Long id);
}
