package com.eventmanagement.repository;
import com.eventmanagement.entity.User; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface UserRepository extends JpaRepository<User,String> { Optional<User> findByEmail(String email); boolean existsByEmail(String email); List<User> findByRole(String role); }
