package org.nttdata.backend.controller;

import lombok.RequiredArgsConstructor;
import org.nttdata.backend.dto.UserRegistrationDTO;
import org.nttdata.backend.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody UserRegistrationDTO registrationDTO){
        authService.registerUser(registrationDTO);
        return ResponseEntity.ok("User registered successfully");
    }
}
