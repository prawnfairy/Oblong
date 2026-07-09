package com.sfb.oblong.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor

public class dashboardResponse {
    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
    private BigDecimal balance;
    private Map<String, BigDecimal> expenseByCategory;
    private List<MonthlyTotal> monthlyTotals;

    @Data
    @Builder
    @AllArgsConstructor
    public static class MonthlyTotal {
        private String month; // e.g. "2026-07"
        private BigDecimal income;
        private BigDecimal expense;
    }    
}