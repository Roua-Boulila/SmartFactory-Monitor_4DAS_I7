package com.smartfactory.userservice.repository;
import com.smartfactory.userservice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface UserRepository extends JpaRepository<User,Long> {
 Optional<User> findByKeycloakId(String keycloakId);
 Optional<User> findByUsername(String username);
 Optional<User> findByEmail(String email);
 boolean existsByUsername(String username);
 boolean existsByEmail(String email);
}
