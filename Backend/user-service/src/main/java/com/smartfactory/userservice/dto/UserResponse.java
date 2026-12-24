package com.smartfactory.userservice.dto;
import com.smartfactory.userservice.entity.Role;
import com.smartfactory.userservice.entity.User;
import java.time.LocalDateTime;
public record UserResponse(Long id,String keycloakId,String firstName,String lastName,String username,
 String email,String phone,boolean enabled,Role role,LocalDateTime createdAt,LocalDateTime updatedAt) {
 public static UserResponse from(User u){return new UserResponse(u.getId(),u.getKeycloakId(),u.getFirstName(),
 u.getLastName(),u.getUsername(),u.getEmail(),u.getPhone(),u.isEnabled(),u.getRole(),u.getCreatedAt(),u.getUpdatedAt());}
}
