package com.smartfactory.userservice.controller;
import com.smartfactory.userservice.dto.*;
import com.smartfactory.userservice.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/auth")
public class AuthController {
 private final UserService service; public AuthController(UserService service){this.service=service;}
 @PostMapping("/register") public AuthResponse register(@Valid @RequestBody RegisterRequest request){return service.register(request);}
 @PostMapping("/login") public AuthResponse login(@Valid @RequestBody LoginRequest request){return service.login(request);}
 @PostMapping("/refresh") public AuthResponse refresh(Authentication authentication){if(authentication==null)throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED);return service.refresh(authentication.getName());}
}
