package org.example.librarymanagementsystem.service;

import org.example.librarymanagementsystem.dto.UserForm;
import org.example.librarymanagementsystem.model.Role;
import org.example.librarymanagementsystem.model.User;
import org.example.librarymanagementsystem.repository.RoleRepository;
import org.example.librarymanagementsystem.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public List<User> findActiveUsers() {
        return userRepository.findAll().stream()
                .filter(User::isActive)
                .toList();
    }

    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    public User save(UserForm form) {
        User user = form.getId() == null ? new User() : findById(form.getId());
        user.setUsername(form.getUsername());
        user.setFullName(form.getFullName());
        user.setActive(form.isActive());

        if (form.getId() == null || (form.getPassword() != null && !form.getPassword().isBlank())) {
            user.setPassword(passwordEncoder.encode(form.getPassword()));
        }

        Set<Role> roles = new HashSet<>(roleRepository.findAllById(form.getRoleIds()));
        if (roles.isEmpty()) {
            throw new IllegalArgumentException("At least one role must be selected");
        }
        user.setRoles(roles);
        return userRepository.save(user);
    }

    public long count() {
        return userRepository.count();
    }
}
