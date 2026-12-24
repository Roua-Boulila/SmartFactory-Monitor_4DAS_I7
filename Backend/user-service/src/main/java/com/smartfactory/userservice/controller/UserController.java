package com.smartfactory.userservice.controller;
import com.smartfactory.userservice.dto.*;
import com.smartfactory.userservice.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/users")
public class UserController {
 private final UserService service;
 public UserController(UserService service){this.service=service;}
 @PostMapping("/profile") @ResponseStatus(HttpStatus.CREATED)
 public UserResponse createMyProfile(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody UserRequest request){
  return service.createProfile(jwt.getSubject(),request);
 }
 @GetMapping @PreAuthorize("hasAnyRole('ADMIN','MANAGER')") public List<UserResponse> all(){return service.findAll();}
 @GetMapping("/{id}") @PreAuthorize("hasAnyRole('ADMIN','MANAGER')") public UserResponse byId(@PathVariable Long id){return service.findById(id);}
 @GetMapping("/username/{username}") @PreAuthorize("hasAnyRole('ADMIN','MANAGER')") public UserResponse byUsername(@PathVariable String username){return service.findByUsername(username);}
 @PutMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") public UserResponse update(@PathVariable Long id,@Valid @RequestBody UserRequest request){return service.update(id,request);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @PreAuthorize("hasRole('ADMIN')") public void delete(@PathVariable Long id){service.delete(id);}
 @PatchMapping("/{id}/status") @PreAuthorize("hasRole('ADMIN')") public UserResponse status(@PathVariable Long id,@Valid @RequestBody StatusRequest request){return service.setStatus(id,request.enabled());}
}
