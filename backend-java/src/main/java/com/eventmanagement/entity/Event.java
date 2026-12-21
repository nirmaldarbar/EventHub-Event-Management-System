package com.eventmanagement.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Stored flat in MySQL, but sent to / read from React in the shape the frontend expects:
 * "_id", nested "venue": {name, address:{...}} and "rating": {average, count}.
 */
@Entity
@Table(name = "events")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Event {
    @Id @Column(length = 36) private String id = UUID.randomUUID().toString();
    @Column(nullable = false, length = 100) private String title;
    @Column(nullable = false, length = 2000) private String description;
    @Column(length = 200) private String shortDescription;
    private String organizer;
    private String organizerName;
    private String category;

    // EAGER + SUBSELECT: the collections are loaded together with the event. Without this the JSON
    // response failed with LazyInitializationException (open-in-view is off).
    @ElementCollection(fetch = FetchType.EAGER) @Fetch(FetchMode.SUBSELECT)
    @CollectionTable(name = "event_tags", joinColumns = @JoinColumn(name = "event_id"))
    @Column(name = "tag") private List<String> tags = new ArrayList<>();

    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String venueName, venueStreet, venueCity, venueState, venueZipCode, venueCountry;
    private Double venueLat, venueLng;
    private Boolean isOnline = false;
    @Column(length = 1000) private String onlineLink;

    @ElementCollection(fetch = FetchType.EAGER) @Fetch(FetchMode.SUBSELECT)
    @CollectionTable(name = "event_images", joinColumns = @JoinColumn(name = "event_id"))
    private List<EventImage> images = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER) @Fetch(FetchMode.SUBSELECT)
    @CollectionTable(name = "event_ticket_types", joinColumns = @JoinColumn(name = "event_id"))
    private List<TicketType> ticketTypes = new ArrayList<>();

    private Integer maxAttendees;
    private Integer currentAttendees = 0;
    private String status = "draft";
    private String privacy = "public";
    private Double ratingAverage = 0d;
    private Integer ratingCount = 0;
    private Boolean featured = false;
    private Integer views = 0;

    @ElementCollection(fetch = FetchType.EAGER) @Fetch(FetchMode.SUBSELECT)
    @CollectionTable(name = "event_requirements", joinColumns = @JoinColumn(name = "event_id"))
    @Column(name = "requirement") private List<String> requirements = new ArrayList<>();

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist void pre() {
        if (id == null) id = UUID.randomUUID().toString();
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
        if (currentAttendees == null) currentAttendees = 0;
        if (status == null) status = "draft";
        ensureTicketIds();
    }
    @PreUpdate void upd() { updatedAt = LocalDateTime.now(); ensureTicketIds(); }

    private void ensureTicketIds() {
        if (ticketTypes == null) return;
        for (TicketType t : ticketTypes) {
            if (t.getTicketId() == null || t.getTicketId().isBlank()) t.setTicketId(UUID.randomUUID().toString());
            if (t.getSold() == null) t.setSold(0);
        }
    }

    // ---- JSON shape expected by the React app ----
    @JsonProperty("_id") public String get_id() { return id; }

    @JsonProperty("venue")
    public Map<String, Object> getVenue() {
        Map<String, Object> address = new LinkedHashMap<>();
        address.put("street", venueStreet);
        address.put("city", venueCity);
        address.put("state", venueState);
        address.put("zipCode", venueZipCode);
        address.put("country", venueCountry);
        Map<String, Object> venue = new LinkedHashMap<>();
        venue.put("name", venueName);
        venue.put("address", address);
        if (venueLat != null && venueLng != null) venue.put("coordinates", Map.of("lat", venueLat, "lng", venueLng));
        return venue;
    }

    @JsonProperty("venue")
    @SuppressWarnings("unchecked")
    public void setVenue(Map<String, Object> v) {
        if (v == null) return;
        if (v.get("name") != null) venueName = String.valueOf(v.get("name"));
        if (v.get("address") instanceof Map<?, ?> raw) {
            Map<String, Object> a = (Map<String, Object>) raw;
            venueStreet = str(a.get("street"));
            venueCity = str(a.get("city"));
            venueState = str(a.get("state"));
            venueZipCode = str(a.get("zipCode"));
            venueCountry = str(a.get("country"));
        }
    }
    private static String str(Object o) { return o == null || String.valueOf(o).isBlank() ? null : String.valueOf(o); }

    @JsonProperty("rating")
    public Map<String, Object> getRating() {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("average", ratingAverage == null ? 0 : ratingAverage);
        r.put("count", ratingCount == null ? 0 : ratingCount);
        return r;
    }

    // ---- plain getters / setters ----
    public String getId() { return id; } public void setId(String v) { id = v; }
    public String getTitle() { return title; } public void setTitle(String v) { title = v; }
    public String getDescription() { return description; } public void setDescription(String v) { description = v; }
    public String getShortDescription() { return shortDescription; } public void setShortDescription(String v) { shortDescription = v; }
    public String getOrganizer() { return organizer; } public void setOrganizer(String v) { organizer = v; }
    public String getOrganizerName() { return organizerName; } public void setOrganizerName(String v) { organizerName = v; }
    public String getCategory() { return category; } public void setCategory(String v) { category = v; }
    public List<String> getTags() { return tags; } public void setTags(List<String> v) { tags = v == null ? new ArrayList<>() : new ArrayList<>(v); }
    public LocalDateTime getStartDate() { return startDate; } public void setStartDate(LocalDateTime v) { startDate = v; }
    public LocalDateTime getEndDate() { return endDate; } public void setEndDate(LocalDateTime v) { endDate = v; }
    public String getVenueName() { return venueName; } public void setVenueName(String v) { venueName = v; }
    public String getVenueStreet() { return venueStreet; } public void setVenueStreet(String v) { venueStreet = v; }
    public String getVenueCity() { return venueCity; } public void setVenueCity(String v) { venueCity = v; }
    public String getVenueState() { return venueState; } public void setVenueState(String v) { venueState = v; }
    public String getVenueZipCode() { return venueZipCode; } public void setVenueZipCode(String v) { venueZipCode = v; }
    public String getVenueCountry() { return venueCountry; } public void setVenueCountry(String v) { venueCountry = v; }
    public Double getVenueLat() { return venueLat; } public void setVenueLat(Double v) { venueLat = v; }
    public Double getVenueLng() { return venueLng; } public void setVenueLng(Double v) { venueLng = v; }
    public Boolean getIsOnline() { return isOnline; } public void setIsOnline(Boolean v) { isOnline = v; }
    public String getOnlineLink() { return onlineLink; } public void setOnlineLink(String v) { onlineLink = v; }
    public List<EventImage> getImages() { return images; } public void setImages(List<EventImage> v) { images = v == null ? new ArrayList<>() : new ArrayList<>(v); }
    public List<TicketType> getTicketTypes() { return ticketTypes; } public void setTicketTypes(List<TicketType> v) { ticketTypes = v == null ? new ArrayList<>() : new ArrayList<>(v); }
    public Integer getMaxAttendees() { return maxAttendees; } public void setMaxAttendees(Integer v) { maxAttendees = v; }
    public Integer getCurrentAttendees() { return currentAttendees; } public void setCurrentAttendees(Integer v) { currentAttendees = v; }
    public String getStatus() { return status; } public void setStatus(String v) { status = v; }
    public String getPrivacy() { return privacy; } public void setPrivacy(String v) { privacy = v; }
    public Double getRatingAverage() { return ratingAverage; } public void setRatingAverage(Double v) { ratingAverage = v; }
    public Integer getRatingCount() { return ratingCount; } public void setRatingCount(Integer v) { ratingCount = v; }
    public Boolean getFeatured() { return featured; } public void setFeatured(Boolean v) { featured = v; }
    public Integer getViews() { return views; } public void setViews(Integer v) { views = v; }
    public List<String> getRequirements() { return requirements; } public void setRequirements(List<String> v) { requirements = v == null ? new ArrayList<>() : new ArrayList<>(v); }
    public LocalDateTime getCreatedAt() { return createdAt; } public LocalDateTime getUpdatedAt() { return updatedAt; }

    @Embeddable
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class EventImage {
        @Column(length = 1000) private String url;
        private String publicId;
        private Boolean isMain = false;
        public String getUrl() { return url; } public void setUrl(String v) { url = v; }
        public String getPublicId() { return publicId; } public void setPublicId(String v) { publicId = v; }
        public Boolean getIsMain() { return isMain; } public void setIsMain(Boolean v) { isMain = v; }
    }

    @Embeddable
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class TicketType {
        private String ticketId;
        private String name;
        @Column(length = 500) private String description;
        private Double price;
        private Integer quantity;
        private Integer sold = 0;
        private LocalDateTime salesStartDate;
        private LocalDateTime salesEndDate;
        private Boolean isActive = true;
        @JsonProperty("_id") public String getTicketId() { return ticketId; }
        @JsonProperty("_id") public void setTicketId(String v) { ticketId = v; }
        public String getName() { return name; } public void setName(String v) { name = v; }
        public String getDescription() { return description; } public void setDescription(String v) { description = v; }
        public Double getPrice() { return price; } public void setPrice(Double v) { price = v; }
        public Integer getQuantity() { return quantity; } public void setQuantity(Integer v) { quantity = v; }
        public Integer getSold() { return sold; } public void setSold(Integer v) { sold = v; }
        public LocalDateTime getSalesStartDate() { return salesStartDate; } public void setSalesStartDate(LocalDateTime v) { salesStartDate = v; }
        public LocalDateTime getSalesEndDate() { return salesEndDate; } public void setSalesEndDate(LocalDateTime v) { salesEndDate = v; }
        public Boolean getIsActive() { return isActive; } public void setIsActive(Boolean v) { isActive = v; }
    }
}
