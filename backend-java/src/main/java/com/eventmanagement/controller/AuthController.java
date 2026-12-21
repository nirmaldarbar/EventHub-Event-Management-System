package com.eventmanagement.controller;
import com.eventmanagement.entity.User; import com.eventmanagement.service.AuthService; import com.eventmanagement.repository.UserRepository; import com.eventmanagement.security.JwtService;
import jakarta.validation.Valid; import jakarta.validation.constraints.*; import org.springframework.web.bind.annotation.*; import org.springframework.http.*; import java.util.*;
@RestController @RequestMapping("/api/v1/auth")
public class AuthController {
 private final AuthService auth;private final JwtService jwt;private final UserRepository users;
 public AuthController(AuthService a,JwtService j,UserRepository u){auth=a;jwt=j;users=u;}
 public record Register(@NotBlank @Size(max=50) String name,@NotBlank @Email String email,@NotBlank @Size(min=6) String password,String role,String phone){}
 public record Login(@NotBlank @Email String email,@NotBlank String password){}
 private Map<String,Object> response(User u,String message){Map<String,Object> safe=new LinkedHashMap<>();safe.put("id",u.getId());safe.put("_id",u.getId());safe.put("name",u.getName());safe.put("email",u.getEmail());safe.put("role",u.getRole());safe.put("profilePhoto",u.getProfilePhoto());safe.put("phone",u.getPhone());safe.put("bio",u.getBio());safe.put("isActive",u.getIsActive());safe.put("createdAt",u.getCreatedAt());Map<String,Object> out=new LinkedHashMap<>();out.put("success",true);out.put("token",jwt.generateToken(u));out.put("message",message);out.put("user",safe);return out;}
 @PostMapping("/register") public ResponseEntity<?> register(@Valid @RequestBody Register r){User u=new User();u.setName(r.name());u.setEmail(r.email());u.setPassword(r.password());u.setRole(r.role());u.setPhone(r.phone());return ResponseEntity.status(201).body(response(auth.register(u),"Registration successful"));}
 @PostMapping("/login") public Map<String,Object> login(@Valid @RequestBody Login r){return response(auth.login(r.email(),r.password()),"Login successful");}
 @GetMapping("/me") public Map<String,Object> me(org.springframework.security.core.Authentication a){User u=users.findById(a.getName()).orElseThrow();Map<String,Object> m=response(u,"User fetched successfully");m.remove("token");m.put("data",m.get("user"));return m;}
 @GetMapping("/logout") public Map<String,Object> logout(){return Map.of("success",true,"message","Logged out successfully");}
 @PostMapping("/forgotpassword") public ResponseEntity<?> forgot(){return ResponseEntity.status(501).body(Map.of("success",false,"error","Password reset email provider is not configured"));}
 @PutMapping("/resetpassword/{token}") public ResponseEntity<?> reset(){return ResponseEntity.status(501).body(Map.of("success",false,"error","Password reset token flow is not configured"));}
 @PutMapping("/updatepassword") public ResponseEntity<?> update(){return ResponseEntity.status(501).body(Map.of("success",false,"error","Password update endpoint requires completion"));}
 @GetMapping("/verify-email/{token}") public Map<String,Object> verify(){return Map.of("success",true,"message","Email verification is not enabled");}
}
