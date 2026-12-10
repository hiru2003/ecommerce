package com.ecommerce.service;

import com.ecommerce.exception.DuplicateResourceException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.model.User;
import com.ecommerce.model.UserRole;
import com.ecommerce.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    public User createUser(User user) {
        String normalizedEmail = user.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("Email already registered: " + normalizedEmail);
        }
        user.setId(null);
        user.setEmail(normalizedEmail);
        if (user.getRole() == null) {
            user.setRole(UserRole.CUSTOMER);
        }
        return userRepository.save(user);
    }

    public User updateUser(Long id, User userDetails) {
        User existing = getUserById(id);
        String normalizedEmail = userDetails.getEmail().trim().toLowerCase();
        if (!existing.getEmail().equalsIgnoreCase(normalizedEmail)
                && userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("Email already registered: " + normalizedEmail);
        }
        existing.setName(userDetails.getName());
        existing.setEmail(normalizedEmail);
        existing.setPassword(userDetails.getPassword());
        existing.setAddress(userDetails.getAddress());
        if (userDetails.getRole() != null) {
            existing.setRole(userDetails.getRole());
        }
        return userRepository.save(existing);
    }

    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }
}
