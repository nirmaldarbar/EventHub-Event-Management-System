package com.eventmanagement.entity;
import jakarta.persistence.*; import java.time.LocalDateTime; import java.util.UUID;
@Entity @Table(name="users")
public class User {
 @Id @Column(length=36) private String id=UUID.randomUUID().toString();
 @Column(nullable=false,length=50) private String name;
 @Column(nullable=false,unique=true) private String email;
 @Column(nullable=false) private String password;
 @Column(nullable=false,length=20) private String role="user";
 private String profilePhoto="default.jpg"; private String phone;
 private String street; private String city; private String state; private String zipCode; private String country;
 @Column(length=500) private String bio; private Boolean isActive=true;
 private LocalDateTime createdAt; private LocalDateTime updatedAt;
 @PrePersist void create(){if(id==null)id=UUID.randomUUID().toString(); if(role==null)role="user";if(isActive==null)isActive=true;if(profilePhoto==null)profilePhoto="default.jpg";createdAt=LocalDateTime.now();updatedAt=createdAt;}
 @PreUpdate void update(){updatedAt=LocalDateTime.now();}
 public String getId(){return id;} public void setId(String v){id=v;}
 public String getName(){return name;} public void setName(String v){name=v;}
 public String getEmail(){return email;} public void setEmail(String v){email=v;}
 public String getPassword(){return password;} public void setPassword(String v){password=v;}
 public String getRole(){return role;} public void setRole(String v){role=v;}
 public String getProfilePhoto(){return profilePhoto;} public void setProfilePhoto(String v){profilePhoto=v;}
 public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
 public String getStreet(){return street;} public void setStreet(String v){street=v;}
 public String getCity(){return city;} public void setCity(String v){city=v;}
 public String getState(){return state;} public void setState(String v){state=v;}
 public String getZipCode(){return zipCode;} public void setZipCode(String v){zipCode=v;}
 public String getCountry(){return country;} public void setCountry(String v){country=v;}
 public String getBio(){return bio;} public void setBio(String v){bio=v;}
 public Boolean getIsActive(){return isActive;} public void setIsActive(Boolean v){isActive=v;}
 public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getUpdatedAt(){return updatedAt;}
}
