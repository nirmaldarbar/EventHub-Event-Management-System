package com.eventmanagement.controller;

import com.eventmanagement.entity.Booking;
import com.eventmanagement.entity.Event;
import com.eventmanagement.realtime.RealtimeService;
import com.eventmanagement.repository.BookingRepository;
import com.eventmanagement.repository.EventRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/v1/bookings")
public class BookingController {

    private final BookingRepository bookings;
    private final EventRepository events;
    private final RealtimeService realtime;
    private final ObjectMapper mapper;

    public BookingController(BookingRepository b, EventRepository e, RealtimeService realtime, ObjectMapper mapper) {
        this.bookings = b;
        this.events = e;
        this.realtime = realtime;
        this.mapper = mapper;
    }

    /** Booking as the React app expects it: with the full `event`, `ticketType` and `attendees`. */
    @SuppressWarnings("unchecked")
    private Map<String, Object> dto(Booking b) {
        Map<String, Object> m = mapper.convertValue(b, Map.class);
        m.put("event", events.findById(b.getEventId()).map(e -> mapper.convertValue(e, Map.class)).orElse(null));
        Map<String, Object> tt = new LinkedHashMap<>();
        tt.put("name", b.getTicketTypeName());
        tt.put("price", b.getTicketTypePrice());
        m.put("ticketType", tt);
        List<Object> attendees = new ArrayList<>();
        if (b.getAttendeesJson() != null) {
            try { attendees = mapper.readValue(b.getAttendeesJson(), new TypeReference<List<Object>>() {}); } catch (Exception ignored) { }
        }
        m.put("attendees", attendees);
        return m;
    }

    private Booking owned(String id, Authentication a) {
        Booking b = bookings.findById(id).orElseThrow(() -> new NoSuchElementException("Booking not found"));
        if (!b.getUserId().equals(a.getName())) throw new SecurityException("Not authorized");
        return b;
    }

    @GetMapping
    public Map<String, Object> all(Authentication a) {
        var list = bookings.findByUserId(a.getName()).stream()
                .sorted(Comparator.comparing(Booking::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(this::dto).toList();
        return Map.of("success", true, "count", list.size(), "data", list);
    }

    @PostMapping
    @Transactional
    public Map<String, Object> create(@RequestBody Map<String, Object> body, Authentication a) {
        Object eventIdRaw = body.get("eventId");
        if (eventIdRaw == null) throw new IllegalArgumentException("eventId is required");
        Event ev = events.findById(String.valueOf(eventIdRaw)).orElseThrow(() -> new NoSuchElementException("Event not found"));
        if (!"published".equals(ev.getStatus())) throw new IllegalArgumentException("This event is not open for booking");

        int qty = 1;
        if (body.get("quantity") instanceof Number n) qty = n.intValue();
        if (qty < 1) throw new IllegalArgumentException("Quantity must be at least 1");

        String ticketTypeId = body.get("ticketTypeId") == null ? null : String.valueOf(body.get("ticketTypeId"));
        List<Event.TicketType> types = ev.getTicketTypes();
        Event.TicketType tt = types.stream().filter(t -> ticketTypeId != null && ticketTypeId.equals(t.getTicketId())).findFirst()
                .orElse(types.isEmpty() ? null : types.get(0));
        if (tt == null) throw new IllegalArgumentException("This event has no tickets");

        int sold = tt.getSold() == null ? 0 : tt.getSold();
        if (tt.getQuantity() != null && sold + qty > tt.getQuantity()) throw new IllegalArgumentException("Not enough tickets left");

        double price = tt.getPrice() == null ? 0 : tt.getPrice();
        Booking b = new Booking();
        b.setUserId(a.getName());
        b.setEventId(ev.getId());
        b.setTicketTypeId(tt.getTicketId());
        b.setTicketTypeName(tt.getName());
        b.setTicketTypePrice(price);
        b.setQuantity(qty);
        b.setTotalAmount(price * qty);
        b.setPaymentStatus(price * qty == 0 ? "paid" : "pending"); // free tickets are confirmed instantly
        try {
            if (body.get("attendees") != null) b.setAttendeesJson(mapper.writeValueAsString(body.get("attendees")));
        } catch (Exception ignored) { }

        tt.setSold(sold + qty);
        ev.setCurrentAttendees((ev.getCurrentAttendees() == null ? 0 : ev.getCurrentAttendees()) + qty);
        Event savedEvent = events.save(ev);
        Booking saved = bookings.save(b);

        realtime.eventChanged("updated", savedEvent, savedEvent.getId());
        realtime.notifyUser(a.getName(), "booking", "Booking created",
                qty + " ticket(s) for \"" + ev.getTitle() + "\"" + ("pending".equals(saved.getPaymentStatus()) ? ". Complete the payment to confirm." : " are confirmed."),
                ev.getId(), saved.getId());
        realtime.notifyUser(ev.getOrganizer(), "booking", "New booking", qty + " ticket(s) booked for \"" + ev.getTitle() + "\".", ev.getId(), saved.getId());
        return Map.of("success", true, "data", dto(saved));
    }

    @GetMapping("/{id}")
    public Map<String, Object> get(@PathVariable String id, Authentication a) {
        return Map.of("success", true, "data", dto(owned(id, a)));
    }

    @PutMapping("/{id}/payment")
    public Map<String, Object> payment(@PathVariable String id, @RequestBody Map<String, Object> body, Authentication a) {
        Booking b = owned(id, a);
        String newStatus = String.valueOf(body.getOrDefault("paymentStatus", "paid"));
        boolean becamePaid = "paid".equals(newStatus) && !"paid".equals(b.getPaymentStatus());
        b.setPaymentStatus(newStatus);
        if (body.get("paymentMethod") != null) b.setPaymentMethod(String.valueOf(body.get("paymentMethod")));
        if (body.get("paymentId") != null) b.setPaymentId(String.valueOf(body.get("paymentId")));
        Booking saved = bookings.save(b);
        if (becamePaid) {
            realtime.notifyUser(a.getName(), "payment", "Payment confirmed", "Your ticket is ready. You can download the pass now.", saved.getEventId(), saved.getId());
        }
        return Map.of("success", true, "data", dto(saved));
    }

    @PutMapping("/{id}/cancel")
    @Transactional
    public Map<String, Object> cancel(@PathVariable String id, @RequestBody(required = false) Map<String, String> body, Authentication a) {
        Booking b = owned(id, a);
        if ("cancelled".equals(b.getStatus())) return Map.of("success", true, "data", dto(b));
        b.setStatus("cancelled");
        b.setPaymentStatus("cancelled");
        b.setCancelledAt(LocalDateTime.now());
        b.setCancellationReason(body == null ? null : body.get("reason"));

        events.findById(b.getEventId()).ifPresent(ev -> {
            int qty = b.getQuantity() == null ? 0 : b.getQuantity();
            ev.setCurrentAttendees(Math.max(0, (ev.getCurrentAttendees() == null ? 0 : ev.getCurrentAttendees()) - qty));
            ev.getTicketTypes().stream().filter(t -> Objects.equals(t.getTicketId(), b.getTicketTypeId())).findFirst()
                    .ifPresent(t -> t.setSold(Math.max(0, (t.getSold() == null ? 0 : t.getSold()) - qty)));
            realtime.eventChanged("updated", events.save(ev), ev.getId());
        });
        Booking saved = bookings.save(b);
        realtime.notifyUser(a.getName(), "booking", "Booking cancelled", "Your booking was cancelled.", saved.getEventId(), saved.getId());
        return Map.of("success", true, "data", dto(saved));
    }

    @PutMapping("/{id}/checkin")
    public Map<String, Object> checkin(@PathVariable String id, Authentication a) {
        Booking b = bookings.findById(id).orElseThrow(() -> new NoSuchElementException("Booking not found"));
        Event ev = events.findById(b.getEventId()).orElseThrow(() -> new NoSuchElementException("Event not found"));
        boolean admin = a.getAuthorities().stream().anyMatch(x -> "ROLE_ADMIN".equals(x.getAuthority()));
        if (!admin && !a.getName().equals(ev.getOrganizer())) throw new SecurityException("Only the organizer can check in guests");
        b.setCheckInStatus(true);
        b.setCheckInTime(LocalDateTime.now());
        return Map.of("success", true, "data", dto(bookings.save(b)));
    }
}
