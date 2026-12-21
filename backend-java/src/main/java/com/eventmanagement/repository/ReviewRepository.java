package com.eventmanagement.repository;
import com.eventmanagement.entity.Review; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface ReviewRepository extends JpaRepository<Review,String> { List<Review> findByEventId(String eventId); }
