package com.eventmanagement.config;

import com.eventmanagement.entity.User;
import com.eventmanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Creates the demo logins on first start (admins cannot self-register). Turn off with SEED_DEMO_USERS=false. */
@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedDemoUsers(UserRepository users, PasswordEncoder encoder, @Value("${app.seed-demo-users:true}") boolean enabled) {
        return args -> {
            if (!enabled) return;
            create(users, encoder, "Admin", "admin@eventhub.com", "Admin@123", "admin");
            create(users, encoder, "Organizer", "organizer@eventhub.com", "Organizer@123", "organizer");
            create(users, encoder, "Demo User", "user@eventhub.com", "User@123", "user");
        };
    }

    private void create(UserRepository users, PasswordEncoder encoder, String name, String email, String password, String role) {
        if (users.existsByEmail(email)) return;
        User u = new User();
        u.setName(name);
        u.setEmail(email);
        u.setPassword(encoder.encode(password));
        u.setRole(role);
        users.save(u);
    }
}
