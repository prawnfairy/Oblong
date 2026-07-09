package com.sfb.oblong.controller;

import com.sfb.oblong.dto.dashboardResponse;
import com.sfb.oblong.model.user;
import com.sfb.oblong.service.transactionService;
import com.sfb.oblong.service.userService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class dashboardController {

    private final transactionService transactionService;
    private final userService userService;

    @GetMapping
    public ResponseEntity<dashboardResponse> getDashboardSummary(Authentication auth) {
        user currentUser = userService.getByEmail(auth.getName());
        dashboardResponse response = transactionService.getSummary(currentUser);
        return ResponseEntity.ok(response);
    }
}
