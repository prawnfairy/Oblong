package com.sfb.oblong.repository;

import com.sfb.oblong.model.category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface categoryRepo extends JpaRepository<category, Long> {

    // Categories owned by the user, plus shared/default ones (user is null)
    List<category> findByUserIdOrUserIsNull(Long userId);

    boolean existsByIdAndUserId(Long id, Long userId);
}
