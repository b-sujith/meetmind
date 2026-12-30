package com.sujith.meetmind.auth.service.impl;

import com.sujith.meetmind.auth.dto.LoginRequest;
import com.sujith.meetmind.auth.dto.LoginResponse;
import com.sujith.meetmind.auth.dto.RegisterRequest;
import com.sujith.meetmind.auth.dto.RegisterResponse;
import com.sujith.meetmind.auth.service.AuthService;
import com.sujith.meetmind.common.exception.DuplicateResourceException;
import com.sujith.meetmind.common.exception.InvalidCredentialsException;
import com.sujith.meetmind.common.security.JwtService;
import com.sujith.meetmind.user.entity.User;
import com.sujith.meetmind.user.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthServiceImpl(UserRepository userRepo, PasswordEncoder passwordEncoder, JwtService jwtService){
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    public RegisterResponse register(RegisterRequest registerRequest){
        if (userRepo.existsByEmail(registerRequest.getEmail())) {
            throw new DuplicateResourceException("Email already registered");
        }

        User newUser = new User();
        newUser.setName(registerRequest.getName());
        newUser.setEmail(registerRequest.getEmail());

        //Encode the password
        String encodedPassword = passwordEncoder.encode(registerRequest.getPassword());
        newUser.setPassword(encodedPassword);

        userRepo.save(newUser);

        RegisterResponse registerResponse = new RegisterResponse();
        registerResponse.setName(newUser.getName());
        registerResponse.setEmail(newUser.getEmail());

        return registerResponse;
    }

    @Override
    public LoginResponse login(LoginRequest request) {

        User user = userRepo.findByEmail(request.getEmail()).orElseThrow(
                () -> new InvalidCredentialsException("Invalid email or password")
        );

        //password not matched
        if(!passwordEncoder.matches(request.getPassword(), user.getPassword())){
            throw new InvalidCredentialsException("Invalid email or password");
        }

        //Token Generation
        String generatedToken = jwtService.generateToken(user.getEmail());

        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setToken(generatedToken);
        loginResponse.setName(user.getName());

        return loginResponse;

    }
}
