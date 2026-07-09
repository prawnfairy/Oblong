package com.sfb.oblong.service;

import com.sfb.oblong.dto.categoryDtos.categoryRequest;
import com.sfb.oblong.dto.categoryDtos.categoryResponse;
import com.sfb.oblong.model.category;
import com.sfb.oblong.model.user;
import com.sfb.oblong.repository.categoryRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class categoryService {

    private final categoryRepo categoryRepository;

    public List<categoryResponse> getAllForUser(user currentUser) {
        return categoryRepository.findByUserIdOrUserIsNull(currentUser.getId())
                .stream()
                .map(c -> new categoryResponse(c.getId(), c.getName(), c.getType(), c.getUser() == null))
                .toList();
    }

    public categoryResponse create(user currentUser, categoryRequest request) {
        category entity = category.builder()
                .name(request.getName())
                .type(request.getType())
                .user(currentUser)
                .build();

        categoryRepository.save(entity);
        return new categoryResponse(entity.getId(), entity.getName(), entity.getType(), false);
    }

    public categoryResponse update(user currentUser, Long categoryId, categoryRequest request) {
        category entity = getOwnedCategoryOrThrow(currentUser, categoryId);
        entity.setName(request.getName());
        entity.setType(request.getType());
        categoryRepository.save(entity);
        return new categoryResponse(entity.getId(), entity.getName(), entity.getType(), false);
    }

    public void delete(user currentUser, Long categoryId) {
        category entity = getOwnedCategoryOrThrow(currentUser, categoryId);
        categoryRepository.delete(entity);
    }

    private category getOwnedCategoryOrThrow(user currentUser, Long categoryId) {
        category entity = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));

        if (entity.getUser() == null || !entity.getUser().getId().equals(currentUser.getId())) {
            throw new SecurityException("You do not have permission to modify this category");
        }
        return entity;
    }
}
