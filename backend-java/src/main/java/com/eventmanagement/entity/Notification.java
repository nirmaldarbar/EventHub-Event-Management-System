package com.eventmanagement.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "notifications")
public class Notification {
    @Id @Column(length = 36) private String id = UUID.randomUUID().toString();
    private String userId;
    private String type;
    private String title;
    @Column(length = 2000) private String message;
    private String eventId;
    private String bookingId;
    private String organizerId;
    // "read" is a reserved word in MySQL, so the column is called is_read
    @Column(name = "is_read") private Boolean read = false;
    private String priority = "medium";
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;

    @PrePersist void pre() {
        if (id == null) id = UUID.randomUUID().toString();
        if (read == null) read = false;
        createdAt = LocalDateTime.now();
        if (expiresAt == null) expiresAt = createdAt.plusDays(30);
    }

    @JsonProperty("_id") public String get_id() { return id; }
    public String getId() { return id; }
    public String getUserId() { return userId; } public void setUserId(String v) { userId = v; }
    public String getType() { return type; } public void setType(String v) { type = v; }
    public String getTitle() { return title; } public void setTitle(String v) { title = v; }
    public String getMessage() { return message; } public void setMessage(String v) { message = v; }
    public String getEventId() { return eventId; } public void setEventId(String v) { eventId = v; }
    public String getBookingId() { return bookingId; } public void setBookingId(String v) { bookingId = v; }
    public String getOrganizerId() { return organizerId; } public void setOrganizerId(String v) { organizerId = v; }
    public Boolean getRead() { return read; } public void setRead(Boolean v) { read = v; }
    public String getPriority() { return priority; } public void setPriority(String v) { priority = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
