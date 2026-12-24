package com.smartfactory.userservice.dto;

import jakarta.validation.constraints.*;

public record RegisterRequest(@NotBlank @Size(max=80) String firstName, @NotBlank @Size(max=80) String lastName,
 @NotBlank @Size(min=3,max=60) String username, @NotBlank @Email @Size(max=150) String email,
 @NotBlank @Size(min=8,max=100) String password, @Size(max=30) String phone) {}
