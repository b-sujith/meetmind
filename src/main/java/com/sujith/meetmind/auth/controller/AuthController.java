package com.sujith.meetmind.auth.controller;

import com.sujith.meetmind.auth.dto.LoginRequest;
import com.sujith.meetmind.auth.dto.LoginResponse;
import com.sujith.meetmind.auth.dto.RegisterRequest;
import com.sujith.meetmind.auth.dto.RegisterResponse;
import com.sujith.meetmind.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    AuthController(AuthService authService){
        this.authService = authService;
    }

    @PostMapping("/register")
    public RegisterResponse register(@Valid @RequestBody RegisterRequest request){
        log.info("inside register method of controlller");
        return authService.register(request);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request){
        return authService.login(request);
    }
}
