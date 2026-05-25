package com.gamehub.identity.application;

import com.gamehub.core.exception.DuplicateElementException;
import com.gamehub.core.exception.StringTooShort;
import com.gamehub.identity.domain.User;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeSet;

/**
 * Service for handling user authentication and registration.
 */
public class AuthService {
    
    private final TreeSet<User> users;

    public AuthService(TreeSet<User> users) {
        this.users = users;
    }

    /**
     * Registers a new user.
     */
    public void register(User user) {
        if (users.stream().anyMatch(u -> u.equals(user))) {
            throw new DuplicateElementException("User already exists.");
        }

        if (user.getPassword() == null || user.getPassword().length() < 6) {
            throw new StringTooShort("Password is too weak (min 6 characters).");
        }

        if (user.getName() == null || user.getName().isBlank()) {
            throw new StringTooShort("Username cannot be empty.");
        }

        users.add(user);
    }

    /**
     * Attempts to log in a user.
     */
    public Optional<User> login(String username, String password) {
        return users.stream()
                .filter(u -> u.getName().equals(username) && Objects.equals(u.getPassword(), password))
                .findFirst();
    }

    public Optional<User> findByName(String name) {
        return users.stream()
                .filter(u -> u.getName().equals(name))
                .findFirst();
    }

    public void update(User user) {
        users.removeIf(u -> u.getName().equals(user.getName()));
        users.add(user);
    }

    public TreeSet<User> getAllUsers() {
        return users;
    }
}
