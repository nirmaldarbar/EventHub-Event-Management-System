package com.eventmanagement.controller;
import com.eventmanagement.repository.*;import org.springframework.web.bind.annotation.*;import java.util.*;
@RestController @RequestMapping("/api/v1/dashboard") public class DashboardController{
 private final EventRepository e;private final BookingRepository b;public DashboardController(EventRepository e,BookingRepository b){this.e=e;this.b=b;}
 @GetMapping("/stats") public Map<String,Object> stats(org.springframework.security.core.Authentication a){var events=e.findByOrganizer(a.getName());int attendees=events.stream().mapToInt(x->x.getCurrentAttendees()==null?0:x.getCurrentAttendees()).sum();return Map.of("success",true,"data",Map.of("stats",Map.of("totalEvents",events.size(),"upcomingEvents",events.stream().filter(x->"published".equals(x.getStatus())&&x.getStartDate()!=null&&x.getStartDate().isAfter(java.time.LocalDateTime.now())).count(),"totalAttendees",attendees,"totalRevenue",0),"recentEvents",events.stream().limit(5).toList(),"recentBookings",List.of()));}
}
