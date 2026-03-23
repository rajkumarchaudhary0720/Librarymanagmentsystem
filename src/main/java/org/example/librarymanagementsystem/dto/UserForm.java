package org.example.librarymanagementsystem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
public class UserForm {

    private Long id;

    @NotBlank
    private String username;

    @Size(min = 4, message = "Password must be at least 4 characters")
    private String password;

    @NotBlank
    private String fullName;

    private boolean active = true;

    private Set<Long> roleIds = new HashSet<>();
}
