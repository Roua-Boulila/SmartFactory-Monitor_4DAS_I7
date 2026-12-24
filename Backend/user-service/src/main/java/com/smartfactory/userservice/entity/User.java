package com.smartfactory.userservice.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity
@Table(name="user_profiles", uniqueConstraints={
 @UniqueConstraint(name="uk_profile_keycloak_id", columnNames="keycloak_id"),
 @UniqueConstraint(name="uk_profile_username", columnNames="username"),
 @UniqueConstraint(name="uk_profile_email", columnNames="email")})
public class User {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="keycloak_id", nullable=false, unique=true, length=100)
 private String keycloakId;
 @Column(nullable=false,length=80) private String firstName;
 @Column(nullable=false,length=80) private String lastName;
 @Column(nullable=false,unique=true,length=60) private String username;
 @Column(nullable=false,unique=true,length=150) private String email;
 @Column(length=30) private String phone;
 @Column(nullable=false) private boolean enabled=true;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private Role role=Role.USER;
 @Column(nullable=false,updatable=false) private LocalDateTime createdAt;
 @Column(nullable=false) private LocalDateTime updatedAt;
 @PrePersist void onCreate(){createdAt=LocalDateTime.now();updatedAt=createdAt;}
 @PreUpdate void onUpdate(){updatedAt=LocalDateTime.now();}
 public Long getId(){return id;} public String getKeycloakId(){return keycloakId;} public void setKeycloakId(String v){keycloakId=v;}
 public String getFirstName(){return firstName;} public void setFirstName(String v){firstName=v;}
 public String getLastName(){return lastName;} public void setLastName(String v){lastName=v;}
 public String getUsername(){return username;} public void setUsername(String v){username=v;}
 public String getEmail(){return email;} public void setEmail(String v){email=v;}
 public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
 public boolean isEnabled(){return enabled;} public void setEnabled(boolean v){enabled=v;}
 public Role getRole(){return role;} public void setRole(Role v){role=v;}
 public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getUpdatedAt(){return updatedAt;}
}
