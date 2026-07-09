package com.sfb.oblong.controller;

import com.sfb.oblong.dto.transactionDtos.transactionRequest;
import com.sfb.oblong.dto.transactionDtos.transactionResponse;
import com.sfb.oblong.model.transactionType;
import com.sfb.oblong.model.user;
import com.sfb.oblong.service.transactionService;
import com.sfb.oblong.service.userService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class transactionController {

    private final transactionService transactionService;
    private final userService userService;

    @GetMapping
    public ResponseEntity<List<transactionResponse>> search(
            Authentication auth,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) transactionType type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {

        user currentUser = userService.getByEmail(auth.getName());
        return ResponseEntity.ok(transactionService.search(currentUser, categoryId, type, from, to));
    }

    @PostMapping
    public ResponseEntity<transactionResponse> create(Authentication auth,
                                                       @Valid @RequestBody transactionRequest request) {
        user currentUser = userService.getByEmail(auth.getName());
        return ResponseEntity.ok(transactionService.create(currentUser, request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<transactionResponse> update(Authentication auth, @PathVariable Long id,
                                                       @Valid @RequestBody transactionRequest request) {
        user currentUser = userService.getByEmail(auth.getName());
        return ResponseEntity.ok(transactionService.update(currentUser, id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(Authentication auth, @PathVariable Long id) {
        user currentUser = userService.getByEmail(auth.getName());
        transactionService.delete(currentUser, id);
        return ResponseEntity.noContent().build();
    }
}
