package com.smartfactory.userservice.service;
import com.smartfactory.userservice.dto.*;
import com.smartfactory.userservice.entity.*;
import com.smartfactory.userservice.event.UserEventPublisher;
import com.smartfactory.userservice.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@Service
@Transactional
public class UserService {
 private final UserRepository users; private final UserEventPublisher events;
 public UserService(UserRepository users,org.springframework.beans.factory.ObjectProvider<UserEventPublisher> events){
  this.users=users;this.events=events.getIfAvailable();
 }
 @Transactional(readOnly=true) public List<UserResponse> findAll(){return users.findAll().stream().map(UserResponse::from).toList();}
 @Transactional(readOnly=true) public UserResponse findById(Long id){return UserResponse.from(get(id));}
 @Transactional(readOnly=true) public UserResponse findByUsername(String username){
  return UserResponse.from(users.findByUsername(username).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User profile not found")));
 }
 public UserResponse createProfile(String keycloakId,UserRequest r){
  if(users.findByKeycloakId(keycloakId).isPresent())throw new ResponseStatusException(HttpStatus.CONFLICT,"Profile already exists");
  if(users.existsByUsername(r.username())||users.existsByEmail(r.email()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Username or email already exists");
  User u=new User();u.setKeycloakId(keycloakId);apply(u,r);u=users.save(u);publish("USER_CREATED",u);return UserResponse.from(u);
 }
 public UserResponse update(Long id,UserRequest r){
  User u=get(id);
  users.findByUsername(r.username()).filter(x->!x.getId().equals(id)).ifPresent(x->{throw new ResponseStatusException(HttpStatus.CONFLICT,"Username already exists");});
  users.findByEmail(r.email()).filter(x->!x.getId().equals(id)).ifPresent(x->{throw new ResponseStatusException(HttpStatus.CONFLICT,"Email already exists");});
  apply(u,r);u=users.save(u);publish("USER_UPDATED",u);return UserResponse.from(u);
 }
 public void delete(Long id){User u=get(id);users.delete(u);publish("USER_DELETED",u);}
 public UserResponse setStatus(Long id,boolean enabled){User u=get(id);u.setEnabled(enabled);u=users.save(u);publish(enabled?"USER_ACTIVATED":"USER_DEACTIVATED",u);return UserResponse.from(u);}
 private void apply(User u,UserRequest r){u.setFirstName(r.firstName());u.setLastName(r.lastName());u.setUsername(r.username());u.setEmail(r.email());u.setPhone(r.phone());u.setRole(r.role());}
 private User get(Long id){return users.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User profile not found"));}
 private void publish(String type,User user){if(events!=null)events.publish(type,user);}
}
