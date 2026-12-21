package com.eventmanagement.repository;
import com.eventmanagement.entity.Booking; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface BookingRepository extends JpaRepository<Booking,String> { List<Booking> findByUserId(String userId); List<Booking> findByEventId(String eventId); }
