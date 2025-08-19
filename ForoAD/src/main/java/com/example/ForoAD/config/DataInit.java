package com.example.ForoAD.config;

import com.example.ForoAD.entity.Role;
import com.example.ForoAD.entity.User;
import com.example.ForoAD.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInit {

    @Bean
    CommandLineRunner seed(UserRepository users, PasswordEncoder encoder) {
        return args -> {
            String email = "admin@foro.com";
            if (!users.existsByEmail(email)) {
                User admin = new User();
                admin.setEmail(email);
                admin.setPasswordHash(encoder.encode("admin123"));
                admin.setRole(Role.ADMIN);
                users.save(admin);
            }
        };
    }
}
