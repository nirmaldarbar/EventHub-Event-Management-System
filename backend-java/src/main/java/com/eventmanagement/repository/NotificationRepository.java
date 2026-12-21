package com.eventmanagement.repository;
import com.eventmanagement.entity.Notification; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface NotificationRepository extends JpaRepository<Notification,String> { List<Notification> findTop50ByUserIdOrderByCreatedAtDesc(String userId); List<Notification> findByUserIdAndReadFalse(String userId); }
