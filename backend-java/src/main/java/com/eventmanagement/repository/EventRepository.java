package com.eventmanagement.repository;
import com.eventmanagement.entity.Event; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface EventRepository extends JpaRepository<Event,String> { List<Event> findByStatus(String status); List<Event> findByFeaturedTrue(); List<Event> findByCategory(String category); List<Event> findByOrganizer(String organizer); }
