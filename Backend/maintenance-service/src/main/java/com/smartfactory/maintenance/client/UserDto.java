package com.smartfactory.maintenance.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UserDto(Long id, String username, String role, Boolean enabled) {
}
