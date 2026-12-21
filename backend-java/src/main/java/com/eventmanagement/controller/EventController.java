package com.eventmanagement.controller;

import com.eventmanagement.entity.Event;
import com.eventmanagement.entity.User;
import com.eventmanagement.realtime.RealtimeService;
import com.eventmanagement.repository.EventRepository;
import com.eventmanagement.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/v1/events")
public class EventController {

    private final EventRepository repo;
    private final UserRepository users;
    private final RealtimeService realtime;

    public EventController(EventRepository repo, UserRepository users, RealtimeService realtime) {
        this.repo = repo;
        this.users = users;
        this.realtime = realtime;
    }

    private static boolean isAdmin(Authentication a) {
        return a != null && a.getAuthorities().stream().anyMatch(x -> "ROLE_ADMIN".equals(x.getAuthority()));
    }
    private static boolean has(String s) { return s != null && !s.isBlank(); }

    @GetMapping
    public Map<String, Object> all(@RequestParam(required = false) String keyword,
                                   @RequestParam(required = false) String search,
                                   @RequestParam(required = false) String category,
                                   @RequestParam(required = false) String status,
                                   @RequestParam(required = false) String featured,
                                   @RequestParam(required = false, defaultValue = "-createdAt") String sort,
                                   @RequestParam(required = false, defaultValue = "1") int page,
                                   @RequestParam(required = false, defaultValue = "12") int limit,
                                   Authentication auth) {
        String q = has(search) ? search : keyword;
        List<Event> list = new ArrayList<>(repo.findAll());

        // Visitors only ever see published events. Admins may ask for any status (or all of them).
        if (has(status)) {
            if (!"published".equalsIgnoreCase(status) && !isAdmin(auth)) status = "published";
            final String st = status;
            list.removeIf(x -> !st.equalsIgnoreCase(x.getStatus()));
        } else if (!isAdmin(auth)) {
            list.removeIf(x -> !"published".equals(x.getStatus()));
        }
        if (has(category)) list.removeIf(x -> !category.equalsIgnoreCase(x.getCategory()));
        if ("true".equalsIgnoreCase(featured)) list.removeIf(x -> !Boolean.TRUE.equals(x.getFeatured()));
        if (has(q)) {
            String needle = q.toLowerCase();
            list.removeIf(x -> !((x.getTitle() != null && x.getTitle().toLowerCase().contains(needle))
                    || (x.getDescription() != null && x.getDescription().toLowerCase().contains(needle))
                    || (x.getVenueName() != null && x.getVenueName().toLowerCase().contains(needle))));
        }

        boolean desc = sort.startsWith("-");
        String field = sort.replaceFirst("^[-+]", "");
        Comparator<Event> cmp = switch (field) {
            case "startDate" -> Comparator.comparing(Event::getStartDate, Comparator.nullsLast(Comparator.naturalOrder()));
            case "title" -> Comparator.comparing(e -> e.getTitle() == null ? "" : e.getTitle().toLowerCase());
            default -> Comparator.comparing(Event::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder()));
        };
        list.sort(desc ? cmp.reversed() : cmp);

        int size = Math.max(1, Math.min(limit, 1000));
        int current = Math.max(1, page);
        int total = list.size();
        int totalPages = Math.max(1, (int) Math.ceil(total / (double) size));
        int from = Math.min((current - 1) * size, total);
        List<Event> slice = list.subList(from, Math.min(from + size, total));

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("success", true);
        out.put("count", slice.size());
        out.put("total", total);
        out.put("currentPage", current);
        out.put("totalPages", totalPages);
        out.put("data", slice);
        return out;
    }

    @GetMapping("/featured")
    public Map<String, Object> featured() {
        var e = repo.findByFeaturedTrue().stream().filter(x -> "published".equals(x.getStatus())).toList();
        return Map.of("success", true, "count", e.size(), "data", e);
    }

    @GetMapping("/category/{category}")
    public Map<String, Object> category(@PathVariable String category) {
        var e = repo.findByCategory(category).stream().filter(x -> "published".equals(x.getStatus())).toList();
        return Map.of("success", true, "count", e.size(), "data", e);
    }

    @GetMapping("/organizer/me")
    public Map<String, Object> mine(Authentication a) {
        var e = repo.findByOrganizer(a.getName());
        return Map.of("success", true, "count", e.size(), "data", e);
    }

    @GetMapping("/{id}")
    public Map<String, Object> one(@PathVariable String id) {
        return Map.of("success", true, "data", repo.findById(id).orElseThrow(() -> new NoSuchElementException("Event not found")));
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Event e, Authentication a) {
        if (!has(e.getTitle())) throw new IllegalArgumentException("Event title is required");
        if (!has(e.getDescription())) throw new IllegalArgumentException("Description is required");
        if (e.getStartDate() == null || e.getEndDate() == null) throw new IllegalArgumentException("Start and end date are required");
        if (e.getEndDate().isBefore(e.getStartDate())) throw new IllegalArgumentException("End date must be after the start date");
        if (!Boolean.TRUE.equals(e.getIsOnline()) && !has(e.getVenueName())) throw new IllegalArgumentException("Venue name is required");

        e.setId(UUID.randomUUID().toString());
        e.setOrganizer(a.getName());
        users.findById(a.getName()).ifPresent(u -> e.setOrganizerName(u.getName()));
        if (!"published".equals(e.getStatus())) e.setStatus("draft");
        e.setFeatured(false);
        e.setCurrentAttendees(0);
        Event saved = repo.save(e);

        realtime.eventChanged("created", saved, saved.getId());
        if ("published".equals(saved.getStatus())) {
            realtime.notifyUser(a.getName(), "event", "Event published", "\"" + saved.getTitle() + "\" is now live.", saved.getId(), null);
        } else {
            realtime.notifyUser(a.getName(), "event", "Draft saved", "\"" + saved.getTitle() + "\" is waiting for admin approval.", saved.getId(), null);
            for (User admin : users.findByRole("admin")) {
                realtime.notifyUser(admin.getId(), "event", "Event needs approval", "\"" + saved.getTitle() + "\" was submitted for review.", saved.getId(), null);
            }
        }
        return ResponseEntity.status(201).body(Map.of("success", true, "data", saved));
    }

    @PutMapping("/{id}")
    public Map<String, Object> update(@PathVariable String id, @RequestBody Event e, Authentication a) {
        Event old = repo.findById(id).orElseThrow(() -> new NoSuchElementException("Event not found"));
        if (!isAdmin(a) && !a.getName().equals(old.getOrganizer())) throw new SecurityException("You can only edit your own events");

        if (e.getTitle() != null) old.setTitle(e.getTitle());
        if (e.getDescription() != null) old.setDescription(e.getDescription());
        if (e.getShortDescription() != null) old.setShortDescription(e.getShortDescription());
        if (e.getCategory() != null) old.setCategory(e.getCategory());
        if (e.getStatus() != null) old.setStatus(e.getStatus());
        if (e.getStartDate() != null) old.setStartDate(e.getStartDate());
        if (e.getEndDate() != null) old.setEndDate(e.getEndDate());
        if (e.getVenueName() != null) {
            old.setVenueName(e.getVenueName()); old.setVenueStreet(e.getVenueStreet()); old.setVenueCity(e.getVenueCity());
            old.setVenueState(e.getVenueState()); old.setVenueZipCode(e.getVenueZipCode()); old.setVenueCountry(e.getVenueCountry());
        }
        if (e.getIsOnline() != null) old.setIsOnline(e.getIsOnline());
        if (e.getOnlineLink() != null) old.setOnlineLink(e.getOnlineLink());
        if (e.getMaxAttendees() != null) old.setMaxAttendees(e.getMaxAttendees());
        if (e.getPrivacy() != null) old.setPrivacy(e.getPrivacy());
        if (!e.getTags().isEmpty()) old.setTags(e.getTags());
        if (!e.getRequirements().isEmpty()) old.setRequirements(e.getRequirements());
        if (!e.getImages().isEmpty()) old.setImages(e.getImages());
        if (!e.getTicketTypes().isEmpty()) old.setTicketTypes(e.getTicketTypes());

        Event saved = repo.save(old);
        realtime.eventChanged("updated", saved, saved.getId());
        return Map.of("success", true, "data", saved);
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable String id, Authentication a) {
        Event old = repo.findById(id).orElseThrow(() -> new NoSuchElementException("Event not found"));
        if (!isAdmin(a) && !a.getName().equals(old.getOrganizer())) throw new SecurityException("You can only delete your own events");
        repo.deleteById(id);
        realtime.eventChanged("deleted", null, id);
        return Map.of("success", true, "data", Map.of());
    }
}
