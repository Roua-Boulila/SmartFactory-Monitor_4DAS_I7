package com.smartfactory.userservice.dto;
import com.smartfactory.userservice.entity.Role;
import jakarta.validation.constraints.*;
public record UserRequest(@NotBlank @Size(max=80) String firstName,
 @NotBlank @Size(max=80) String lastName, @NotBlank @Size(min=3,max=60) String username,
 @NotBlank @Email @Size(max=150) String email, @Size(max=30) String phone,
 @NotNull Role role) {}
