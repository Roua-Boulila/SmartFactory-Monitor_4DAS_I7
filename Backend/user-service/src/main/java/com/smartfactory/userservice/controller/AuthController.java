package com.smartfactory.userservice.controller;
import com.smartfactory.userservice.dto.CurrentUserResponse;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController
@RequestMapping("/api/auth")
public class AuthController {
 @GetMapping("/me")
 public CurrentUserResponse me(@AuthenticationPrincipal Jwt jwt){
  Map<String,Object> access=jwt.getClaim("realm_access");
  List<String> roles=access!=null && access.get("roles") instanceof Collection<?> c
   ? c.stream().map(Object::toString).toList():List.of();
  return new CurrentUserResponse(jwt.getSubject(),jwt.getClaimAsString("preferred_username"),
   jwt.getClaimAsString("email"),jwt.getClaimAsString("given_name"),jwt.getClaimAsString("family_name"),roles);
 }
}
