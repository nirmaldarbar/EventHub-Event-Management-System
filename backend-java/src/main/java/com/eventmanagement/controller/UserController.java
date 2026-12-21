package com.eventmanagement.controller;
import com.eventmanagement.entity.User;import com.eventmanagement.repository.UserRepository;import org.springframework.web.bind.annotation.*;import java.util.*;
@RestController @RequestMapping("/api/v1/users") public class UserController{
 private final UserRepository r;public UserController(UserRepository r){this.r=r;}
 private Map<String,Object> safe(User u){Map<String,Object> m=new LinkedHashMap<>();m.put("id",u.getId());m.put("_id",u.getId());m.put("name",u.getName());m.put("email",u.getEmail());m.put("role",u.getRole());m.put("profilePhoto",u.getProfilePhoto());m.put("phone",u.getPhone());m.put("bio",u.getBio());m.put("isActive",u.getIsActive());return m;}
 @GetMapping public Map<String,Object> all(){var x=r.findAll().stream().map(this::safe).toList();return Map.of("success",true,"count",x.size(),"data",x);}
 @GetMapping("/{id}") public Map<String,Object> one(@PathVariable String id){return Map.of("success",true,"data",safe(r.findById(id).orElseThrow()));}
 @PutMapping("/{id}") public Map<String,Object> update(@PathVariable String id,@RequestBody Map<String,Object> d,org.springframework.security.core.Authentication a){if(!id.equals(a.getName()))throw new SecurityException("Not authorized");User u=r.findById(id).orElseThrow();if(d.get("name")!=null)u.setName(d.get("name").toString());if(d.get("phone")!=null)u.setPhone(d.get("phone").toString());if(d.get("bio")!=null)u.setBio(d.get("bio").toString());return Map.of("success",true,"data",safe(r.save(u)));}
 @DeleteMapping("/{id}") public Map<String,Object> delete(@PathVariable String id){r.deleteById(id);return Map.of("success",true,"data",Map.of());}
 @PutMapping("/{id}/photo") public Map<String,Object> photo(@PathVariable String id){throw new UnsupportedOperationException("Configure multipart image storage before enabling photo uploads");}
}
