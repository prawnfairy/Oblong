package com.sfb.oblong.controller;

import com.sfb.oblong.dto.categoryDtos.categoryRequest;
import com.sfb.oblong.dto.categoryDtos.categoryResponse;
import com.sfb.oblong.model.user;
import com.sfb.oblong.service.categoryService;
import com.sfb.oblong.service.userService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class categoryController {

    private final categoryService categoryService;
    private final userService userService;

    @GetMapping
    public ResponseEntity<List<categoryResponse>> getAll(Authentication auth) {
        user currentUser = userService.getByEmail(auth.getName());
        return ResponseEntity.ok(categoryService.getAllForUser(currentUser));
    }

    @PostMapping
    public ResponseEntity<categoryResponse> create(Authentication auth, @Valid @RequestBody categoryRequest request) {
        user currentUser = userService.getByEmail(auth.getName());
        return ResponseEntity.ok(categoryService.create(currentUser, request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<categoryResponse> update(Authentication auth, @PathVariable Long id,
                                                    @Valid @RequestBody categoryRequest request) {
        user currentUser = userService.getByEmail(auth.getName());
        return ResponseEntity.ok(categoryService.update(currentUser, id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(Authentication auth, @PathVariable Long id) {
        user currentUser = userService.getByEmail(auth.getName());
        categoryService.delete(currentUser, id);
        return ResponseEntity.noContent().build();
    }
}
