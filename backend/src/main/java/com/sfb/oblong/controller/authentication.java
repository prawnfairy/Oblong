package com.sfb.oblong.controller;

import com.sfb.oblong.dto.authResponse;
import com.sfb.oblong.dto.loginRequest;
import com.sfb.oblong.dto.registerRequest;
import com.sfb.oblong.service.userService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class authentication {

    private final userService userService;

    @PostMapping("/register")
    public ResponseEntity<authResponse> register(@Valid @RequestBody registerRequest request) {
        return ResponseEntity.ok(userService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<authResponse> login(@Valid @RequestBody loginRequest request) {
        return ResponseEntity.ok(userService.login(request));
    }
}
