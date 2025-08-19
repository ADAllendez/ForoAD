package com.example.ForoAD.controller;

import com.example.ForoAD.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/debug")
public class DebugController {

    private final UserRepository userRepository;

    public DebugController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/me")
    public Map<String, Object> me(Authentication auth) {
        return Map.of(
                "authenticated", auth != null,
                "name", auth != null ? auth.getName() : null,
                "authorities", auth != null ? auth.getAuthorities() : List.of()
        );
    }

    @GetMapping("/user-in-db")
    public Map<String, Object> userInDb(Authentication auth) {
        String email = auth.getName();
        var opt = userRepository.findByEmail(email);
        return Map.of(
                "email", email,
                "exists", opt.isPresent(),
                "id", opt.map(u -> u.getId()).orElse(null)
        );
    }
}
