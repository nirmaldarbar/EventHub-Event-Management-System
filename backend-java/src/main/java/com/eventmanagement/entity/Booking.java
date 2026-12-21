package com.eventmanagement.entity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*; import java.time.*; import java.util.*;
@Entity @Table(name="bookings")
public class Booking {
 @Id @Column(length=36) private String id=UUID.randomUUID().toString();
 private String userId; private String eventId; private String ticketTypeName; private Double ticketTypePrice;
 private Integer quantity; private Double totalAmount; private String paymentStatus="pending"; private String paymentMethod="stripe"; private String paymentId;
 private Boolean checkInStatus=false; private LocalDateTime checkInTime; @Column(unique=true) private String ticketNumber;
 @Column(length=4000) private String qrCode; private String specialRequirements; private String ticketTypeId; @Column(length=4000) private String attendeesJson; private String status="active"; private LocalDateTime cancelledAt; private String cancellationReason; private LocalDateTime createdAt; private LocalDateTime updatedAt;
 @PrePersist void pre(){if(id==null)id=UUID.randomUUID().toString();if(ticketNumber==null)ticketNumber="EVT-"+UUID.randomUUID().toString().substring(0,8).toUpperCase();createdAt=LocalDateTime.now();updatedAt=createdAt;}
 @PreUpdate void upd(){updatedAt=LocalDateTime.now();}
 @JsonProperty("_id") public String get_id(){return id;}
 public String getTicketTypeId(){return ticketTypeId;} public void setTicketTypeId(String v){ticketTypeId=v;}
 @JsonIgnore public String getAttendeesJson(){return attendeesJson;} public void setAttendeesJson(String v){attendeesJson=v;}
 public String getId(){return id;} public void setId(String v){id=v;} public String getUserId(){return userId;} public void setUserId(String v){userId=v;}
 public String getEventId(){return eventId;} public void setEventId(String v){eventId=v;} public String getTicketTypeName(){return ticketTypeName;} public void setTicketTypeName(String v){ticketTypeName=v;}
 public Double getTicketTypePrice(){return ticketTypePrice;} public void setTicketTypePrice(Double v){ticketTypePrice=v;} public Integer getQuantity(){return quantity;} public void setQuantity(Integer v){quantity=v;}
 public Double getTotalAmount(){return totalAmount;} public void setTotalAmount(Double v){totalAmount=v;} public String getPaymentStatus(){return paymentStatus;} public void setPaymentStatus(String v){paymentStatus=v;}
 public String getPaymentMethod(){return paymentMethod;} public void setPaymentMethod(String v){paymentMethod=v;} public String getPaymentId(){return paymentId;} public void setPaymentId(String v){paymentId=v;}
 public Boolean getCheckInStatus(){return checkInStatus;} public void setCheckInStatus(Boolean v){checkInStatus=v;} public LocalDateTime getCheckInTime(){return checkInTime;} public void setCheckInTime(LocalDateTime v){checkInTime=v;}
 public String getTicketNumber(){return ticketNumber;} public String getQrCode(){return qrCode;} public String getSpecialRequirements(){return specialRequirements;} public void setSpecialRequirements(String v){specialRequirements=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;} public LocalDateTime getCancelledAt(){return cancelledAt;} public void setCancelledAt(LocalDateTime v){cancelledAt=v;} public String getCancellationReason(){return cancellationReason;} public void setCancellationReason(String v){cancellationReason=v;} public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getUpdatedAt(){return updatedAt;}
}
