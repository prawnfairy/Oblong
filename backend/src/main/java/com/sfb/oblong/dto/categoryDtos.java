package com.sfb.oblong.dto;

import com.sfb.oblong.model.transactionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

public class categoryDtos {
    @Data
    public static class categoryRequest {
        @NotBlank
        private String name;

        @NotNull
        private transactionType type;
    }

    @Data
    @AllArgsConstructor
    public static class categoryResponse {
        private Long id;
        private String name;
        private transactionType type;
        private boolean shared; // true if it's a default category (no owner)
    }
}