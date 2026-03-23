package org.example.librarymanagementsystem.controller;

import org.example.librarymanagementsystem.dto.UserForm;
import org.example.librarymanagementsystem.model.Role;
import org.example.librarymanagementsystem.model.User;
import org.example.librarymanagementsystem.repository.RoleRepository;
import org.example.librarymanagementsystem.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.stream.Collectors;

@Controller
public class UserController {

    private final UserService userService;
    private final RoleRepository roleRepository;

    public UserController(UserService userService, RoleRepository roleRepository) {
        this.userService = userService;
        this.roleRepository = roleRepository;
    }

    @GetMapping("/users")
    public String listUsers(Model model) {
        model.addAttribute("users", userService.findAll());
        return "users/list";
    }

    @GetMapping("/users/new")
    public String createUserForm(Model model) {
        populateForm(model, new UserForm());
        return "users/form";
    }

    @GetMapping("/users/{id}/edit")
    public String editUserForm(@PathVariable Long id, Model model) {
        User user = userService.findById(id);
        UserForm form = new UserForm();
        form.setId(user.getId());
        form.setUsername(user.getUsername());
        form.setPassword("");
        form.setFullName(user.getFullName());
        form.setActive(user.isActive());
        form.setRoleIds(user.getRoles().stream().map(Role::getId).collect(Collectors.toSet()));
        populateForm(model, form);
        return "users/form";
    }

    @PostMapping("/users")
    public String saveUser(@ModelAttribute("userForm") UserForm form,
                           BindingResult bindingResult,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        if (form.getFullName() == null || form.getFullName().isBlank()) {
            bindingResult.addError(new FieldError("userForm", "fullName", "Full name is required"));
        }
        if (form.getUsername() == null || form.getUsername().isBlank()) {
            bindingResult.addError(new FieldError("userForm", "username", "Username is required"));
        }
        if (form.getId() == null && (form.getPassword() == null || form.getPassword().length() < 4)) {
            bindingResult.addError(new FieldError("userForm", "password", "Password must be at least 4 characters"));
        }
        if (form.getId() != null && form.getPassword() != null && !form.getPassword().isBlank() && form.getPassword().length() < 4) {
            bindingResult.addError(new FieldError("userForm", "password", "Password must be at least 4 characters"));
        }

        if (bindingResult.hasErrors()) {
            populateForm(model, form);
            return "users/form";
        }

        try {
            userService.save(form);
            redirectAttributes.addFlashAttribute("successMessage", "User saved successfully.");
            return "redirect:/users";
        } catch (IllegalArgumentException ex) {
            bindingResult.reject("userError", ex.getMessage());
            populateForm(model, form);
            return "users/form";
        }
    }

    private void populateForm(Model model, UserForm form) {
        model.addAttribute("userForm", form);
        model.addAttribute("roles", roleRepository.findAll());
    }
}
