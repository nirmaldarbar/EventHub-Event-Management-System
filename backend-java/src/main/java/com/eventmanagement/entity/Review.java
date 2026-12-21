package com.eventmanagement.entity;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*; import java.time.*; import java.util.*;
@Entity @Table(name="reviews",uniqueConstraints=@UniqueConstraint(columnNames={"userId","eventId"}))
public class Review {
 @Id @Column(length=36) private String id=UUID.randomUUID().toString(); private String userId; private String eventId; private Integer rating;
 @Column(length=1000) private String comment; private Boolean isVerified=false; private LocalDateTime createdAt; private LocalDateTime updatedAt;
 @PrePersist void pre(){if(id==null)id=UUID.randomUUID().toString();createdAt=LocalDateTime.now();updatedAt=createdAt;}
 @PreUpdate void upd(){updatedAt=LocalDateTime.now();}
 @JsonProperty("_id") public String get_id(){return id;} public String getId(){return id;} public String getUserId(){return userId;} public void setUserId(String v){userId=v;} public String getEventId(){return eventId;} public void setEventId(String v){eventId=v;} public Integer getRating(){return rating;} public void setRating(Integer v){rating=v;} public String getComment(){return comment;} public void setComment(String v){comment=v;} public Boolean getIsVerified(){return isVerified;} public void setIsVerified(Boolean v){isVerified=v;}
}
