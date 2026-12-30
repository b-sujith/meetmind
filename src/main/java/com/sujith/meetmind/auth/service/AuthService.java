package com.sujith.meetmind.auth.service;

import com.sujith.meetmind.auth.dto.LoginRequest;
import com.sujith.meetmind.auth.dto.LoginResponse;
import com.sujith.meetmind.auth.dto.RegisterRequest;
import com.sujith.meetmind.auth.dto.RegisterResponse;

public interface AuthService {

    RegisterResponse register(RegisterRequest request);

    LoginResponse login(LoginRequest request);
}
