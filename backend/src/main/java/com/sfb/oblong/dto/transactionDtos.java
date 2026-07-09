package com.sfb.oblong.dto;

import com.sfb.oblong.model.transactionType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

public class transactionDtos {
    @Data
    public static class transactionRequest {
        @NotNull
        private BigDecimal amount;

        @NotNull
        private transactionType type;

        private Long categoryId;

        private String description;

        @NotNull
        private LocalDate date;

        private String receiptImageUrl;
    }

    @Data
    @Builder
    @AllArgsConstructor
    public static class transactionResponse {
        private Long id;
        private BigDecimal amount;
        private transactionType type;
        private Long categoryId;
        private String categoryName;
        private String description;
        private LocalDate date;
        private String receiptImageUrl;
    }    
}