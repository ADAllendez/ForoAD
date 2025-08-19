package com.example.ForoAD.controller;

import com.example.ForoAD.dto.LoginRequest;
import com.example.ForoAD.dto.TokenResponse;
import com.example.ForoAD.security.Jwt;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authManager;
    private final Jwt jwt;

    public AuthController(AuthenticationManager authManager, Jwt jwt) {
        this.authManager = authManager;
        this.jwt = jwt;
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody @Valid LoginRequest req) {
        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword())
        );

        String token = jwt.generate(auth.getName()); // subject = email
        return ResponseEntity.ok(new TokenResponse(token));
    }
    @GetMapping("/me")
    public Map<String,String>me(org.springframework.security.core.Authentication auth){
        return Map.of("email ",auth.getName());
    }
}
