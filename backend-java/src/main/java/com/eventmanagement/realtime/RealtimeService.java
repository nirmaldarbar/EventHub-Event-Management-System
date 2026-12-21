package com.eventmanagement.realtime;

import com.eventmanagement.entity.Event;
import com.eventmanagement.entity.Notification;
import com.eventmanagement.repository.NotificationRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

/** Saves notifications and pushes live updates to the browser over WebSocket (STOMP). */
@Service
public class RealtimeService {

    private final SimpMessagingTemplate ws;
    private final NotificationRepository notifications;
    private final ObjectMapper mapper;

    public RealtimeService(SimpMessagingTemplate ws, NotificationRepository notifications, ObjectMapper mapper) {
        this.ws = ws;
        this.notifications = notifications;
        this.mapper = mapper;
    }

    /** Stores a notification for the user and pushes it to /user/queue/notifications. */
    public void notifyUser(String userId, String type, String title, String message, String eventId, String bookingId) {
        if (userId == null) return;
        try {
            Notification n = new Notification();
            n.setUserId(userId);
            n.setType(type);
            n.setTitle(title);
            n.setMessage(message);
            n.setEventId(eventId);
            n.setBookingId(bookingId);
            Notification saved = notifications.save(n);
            ws.convertAndSendToUser(userId, "/queue/notifications", mapper.convertValue(saved, Map.class));
        } catch (Exception ex) {
            // A notification problem must never break the main request (create event, booking...)
            System.err.println("Could not send notification: " + ex.getMessage());
        }
    }

    /**
     * Tells every connected browser that an event changed. Only published events include their data,
     * so drafts are never leaked to other visitors.
     * action: "created" | "updated" | "deleted"
     */
    public void eventChanged(String action, Event event, String eventId) {
        try {
            Map<String, Object> msg = new LinkedHashMap<>();
            msg.put("type", action);
            msg.put("eventId", eventId);
            boolean visible = event != null && "published".equals(event.getStatus()) && !"deleted".equals(action);
            msg.put("event", visible ? mapper.convertValue(event, Map.class) : null);
            ws.convertAndSend("/topic/events", msg);
        } catch (Exception ex) {
            System.err.println("Could not broadcast event update: " + ex.getMessage());
        }
    }
}
