package com.sfb.oblong.service;

import com.sfb.oblong.dto.authResponse;
import com.sfb.oblong.dto.loginRequest;
import com.sfb.oblong.dto.registerRequest;
import com.sfb.oblong.model.user;
import com.sfb.oblong.repository.userRepo;
import com.sfb.oblong.security.util;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class userService {

    private final userRepo userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final util jwtUtil;

    public authResponse register(registerRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email is already registered");
        }

        user entity = user.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .build();

        userRepository.save(entity);

        String token = jwtUtil.generateToken(entity.getEmail());
        return new authResponse(token, entity.getName(), entity.getEmail());
    }

    public authResponse login(loginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        user entity = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

        String token = jwtUtil.generateToken(entity.getEmail());
        return new authResponse(token, entity.getName(), entity.getEmail());
    }

    public user getByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }
}
