package com.eventmanagement.service;
import com.eventmanagement.entity.User; import com.eventmanagement.repository.UserRepository; import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.stereotype.Service;
@Service public class AuthService {
 private final UserRepository repo; private final PasswordEncoder encoder;
 public AuthService(UserRepository r,PasswordEncoder e){repo=r;encoder=e;}
 public User register(User u){u.setEmail(u.getEmail().trim().toLowerCase());if(repo.existsByEmail(u.getEmail()))throw new IllegalArgumentException("User already exists with this email");if(u.getRole()==null||!java.util.List.of("user","organizer").contains(u.getRole()))u.setRole("user");u.setPassword(encoder.encode(u.getPassword()));return repo.save(u);}
 public User login(String email,String password){User u=repo.findByEmail(email.trim().toLowerCase()).orElseThrow(()->new IllegalArgumentException("Invalid credentials"));if(!encoder.matches(password,u.getPassword()))throw new IllegalArgumentException("Invalid credentials");if(!Boolean.TRUE.equals(u.getIsActive()))throw new IllegalArgumentException("Account is deactivated");return u;}
}
