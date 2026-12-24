package com.smartfactory.userservice.dto;
import jakarta.validation.constraints.NotNull;
public record StatusRequest(@NotNull Boolean enabled) {}
