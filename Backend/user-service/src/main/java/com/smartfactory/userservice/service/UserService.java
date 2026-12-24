package com.smartfactory.userservice.service;

import com.smartfactory.userservice.dto.*;
import com.smartfactory.userservice.entity.*;
import com.smartfactory.userservice.event.UserEventPublisher;
import com.smartfactory.userservice.repository.UserRepository;
import com.smartfactory.userservice.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service @Transactional
public class UserService {
 private final UserRepository users; private final PasswordEncoder encoder; private final JwtService jwt; private final UserEventPublisher events;
 public UserService(UserRepository users,PasswordEncoder encoder,JwtService jwt,org.springframework.beans.factory.ObjectProvider<UserEventPublisher> events){this.users=users;this.encoder=encoder;this.jwt=jwt;this.events=events.getIfAvailable();}
 public AuthResponse register(RegisterRequest r){if(users.existsByUsername(r.username()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Username already exists");if(users.existsByEmail(r.email()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Email already exists");User u=new User();u.setFirstName(r.firstName());u.setLastName(r.lastName());u.setUsername(r.username());u.setEmail(r.email());u.setPassword(encoder.encode(r.password()));u.setPhone(r.phone());u.setRole(Role.TECHNICIAN);u=users.save(u);publish("USER_CREATED",u);return auth(u);}
 public AuthResponse login(LoginRequest r){User u=users.findByUsername(r.username()).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid credentials"));if(!u.isEnabled()||!encoder.matches(r.password(),u.getPassword()))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid credentials or disabled account");return auth(u);}
 public AuthResponse refresh(String username){User u=getEntityByUsername(username);if(!u.isEnabled())throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Account disabled");return auth(u);}
 public List<UserResponse> findAll(){return users.findAll().stream().map(UserResponse::from).toList();}
 @Transactional(readOnly=true) public UserResponse findById(Long id){return UserResponse.from(getEntity(id));}
 public UserResponse update(Long id,UserRequest r){User u=getEntity(id);if(users.findByUsername(r.username()).filter(x->!x.getId().equals(id)).isPresent())throw new ResponseStatusException(HttpStatus.CONFLICT,"Username already exists");if(users.findByEmail(r.email()).filter(x->!x.getId().equals(id)).isPresent())throw new ResponseStatusException(HttpStatus.CONFLICT,"Email already exists");u.setFirstName(r.firstName());u.setLastName(r.lastName());u.setUsername(r.username());u.setEmail(r.email());u.setPhone(r.phone());u.setRole(r.role());if(r.password()!=null&&!r.password().isBlank())u.setPassword(encoder.encode(r.password()));u=users.save(u);publish("USER_UPDATED",u);return UserResponse.from(u);}
 public void delete(Long id){User u=getEntity(id);users.delete(u);publish("USER_DELETED",u);}
 public UserResponse setStatus(Long id,boolean enabled){User u=getEntity(id);u.setEnabled(enabled);u=users.save(u);publish(enabled?"USER_ACTIVATED":"USER_DEACTIVATED",u);return UserResponse.from(u);}
 public UserResponse findByUsername(String username){return UserResponse.from(getEntityByUsername(username));}
 private User getEntity(Long id){return users.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));}
 private User getEntityByUsername(String username){return users.findByUsername(username).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));}
 private AuthResponse auth(User u){return new AuthResponse(jwt.generate(u),"Bearer",jwt.getExpirationMs()/1000,UserResponse.from(u));}
 private void publish(String type,User user){if(events!=null)events.publish(type,user);}
}
