package com.eventmanagement.controller;

import com.eventmanagement.entity.Notification;
import com.eventmanagement.repository.NotificationRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {
    private final NotificationRepository r;
    public NotificationController(NotificationRepository r) { this.r = r; }

    @GetMapping
    public Map<String, Object> all(Authentication a) {
        return Map.of("success", true, "data", r.findTop50ByUserIdOrderByCreatedAtDesc(a.getName()));
    }

    @PutMapping("/{id}/read")
    public Map<String, Object> read(@PathVariable String id, Authentication a) {
        Notification n = r.findById(id).orElseThrow(() -> new NoSuchElementException("Notification not found"));
        if (!n.getUserId().equals(a.getName())) throw new SecurityException("Not authorized");
        n.setRead(true);
        return Map.of("success", true, "data", r.save(n));
    }

    @PutMapping("/read-all")
    public Map<String, Object> readAll(Authentication a) {
        var unread = r.findByUserIdAndReadFalse(a.getName());
        unread.forEach(n -> n.setRead(true));
        r.saveAll(unread);
        return Map.of("success", true, "message", "All notifications marked as read");
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable String id, Authentication a) {
        Notification n = r.findById(id).orElseThrow(() -> new NoSuchElementException("Notification not found"));
        if (!n.getUserId().equals(a.getName())) throw new SecurityException("Not authorized");
        r.delete(n);
        return Map.of("success", true, "data", Map.of());
    }
}
