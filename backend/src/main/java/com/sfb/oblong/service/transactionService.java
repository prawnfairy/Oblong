package com.sfb.oblong.service;

import com.sfb.oblong.dto.dashboardResponse;
import com.sfb.oblong.dto.dashboardResponse.MonthlyTotal;
import com.sfb.oblong.dto.transactionDtos.transactionRequest;
import com.sfb.oblong.dto.transactionDtos.transactionResponse;
import com.sfb.oblong.model.*;
import com.sfb.oblong.repository.categoryRepo;
import com.sfb.oblong.repository.transactionRepo;
import com.sfb.oblong.repository.transactionSpecs;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class transactionService {

    private final transactionRepo transactionRepository;
    private final categoryRepo categoryRepository;

    public List<transactionResponse> search(user currentUser, Long categoryId, transactionType type,
                                             LocalDate from, LocalDate to) {

        Specification<transaction> spec = Specification
                .where(transactionSpecs.belongsToUser(currentUser.getId()))
                .and(transactionSpecs.hasCategory(categoryId))
                .and(transactionSpecs.hasType(type))
                .and(transactionSpecs.dateFrom(from))
                .and(transactionSpecs.dateTo(to));

        return transactionRepository.findAll(spec)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public transactionResponse create(user currentUser, transactionRequest request) {
        category cat = resolveCategory(request.getCategoryId());

        transaction entity = transaction.builder()
                .user(currentUser)
                .category(cat)
                .amount(request.getAmount())
                .type(request.getType())
                .description(request.getDescription())
                .date(request.getDate())
                .receiptImageUrl(request.getReceiptImageUrl())
                .build();

        transactionRepository.save(entity);
        return toResponse(entity);
    }

    public transactionResponse update(user currentUser, Long id, transactionRequest request) {
        transaction entity = getOwnedOrThrow(currentUser, id);
        category cat = resolveCategory(request.getCategoryId());

        entity.setAmount(request.getAmount());
        entity.setType(request.getType());
        entity.setCategory(cat);
        entity.setDescription(request.getDescription());
        entity.setDate(request.getDate());
        if (request.getReceiptImageUrl() != null) {
            entity.setReceiptImageUrl(request.getReceiptImageUrl());
        }

        transactionRepository.save(entity);
        return toResponse(entity);
    }

    public void delete(user currentUser, Long id) {
        transaction entity = getOwnedOrThrow(currentUser, id);
        transactionRepository.delete(entity);
    }

    public dashboardResponse getSummary(user currentUser) {
        List<transaction> all = transactionRepository.findAll(
                transactionSpecs.belongsToUser(currentUser.getId()));

        BigDecimal totalIncome = sumByType(all, transactionType.INCOME);
        BigDecimal totalExpense = sumByType(all, transactionType.EXPENSE);

        Map<String, BigDecimal> expenseByCategory = all.stream()
                .filter(t -> t.getType() == transactionType.EXPENSE)
                .collect(Collectors.groupingBy(
                        t -> t.getCategory() != null ? t.getCategory().getName() : "Uncategorized",
                        Collectors.reducing(BigDecimal.ZERO, transaction::getAmount, BigDecimal::add)
                ));

        DateTimeFormatter monthFormatter = DateTimeFormatter.ofPattern("yyyy-MM");
        Map<String, BigDecimal> incomeByMonth = new TreeMap<>();
        Map<String, BigDecimal> expenseByMonth = new TreeMap<>();

        for (transaction t : all) {
            String month = t.getDate().format(monthFormatter);
            Map<String, BigDecimal> target = t.getType() == transactionType.INCOME ? incomeByMonth : expenseByMonth;
            target.merge(month, t.getAmount(), BigDecimal::add);
        }

        Map<String, BigDecimal> allMonths = new TreeMap<>(incomeByMonth);
        expenseByMonth.forEach(allMonths::putIfAbsent);

        List<MonthlyTotal> monthlyTotals = allMonths.keySet().stream()
                .map(month -> MonthlyTotal.builder()
                        .month(month)
                        .income(incomeByMonth.getOrDefault(month, BigDecimal.ZERO))
                        .expense(expenseByMonth.getOrDefault(month, BigDecimal.ZERO))
                        .build())
                .toList();

        return dashboardResponse.builder()
                .totalIncome(totalIncome)
                .totalExpense(totalExpense)
                .balance(totalIncome.subtract(totalExpense))
                .expenseByCategory(expenseByCategory)
                .monthlyTotals(monthlyTotals)
                .build();
    }

    private BigDecimal sumByType(List<transaction> transactions, transactionType type) {
        return transactions.stream()
                .filter(t -> t.getType() == type)
                .map(transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private category resolveCategory(Long categoryId) {
        if (categoryId == null) return null;
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
    }

    private transaction getOwnedOrThrow(user currentUser, Long id) {
        transaction entity = transactionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));

        if (!entity.getUser().getId().equals(currentUser.getId())) {
            throw new SecurityException("You do not have permission to modify this transaction");
        }
        return entity;
    }

    private transactionResponse toResponse(transaction t) {
        return transactionResponse.builder()
                .id(t.getId())
                .amount(t.getAmount())
                .type(t.getType())
                .categoryId(t.getCategory() != null ? t.getCategory().getId() : null)
                .categoryName(t.getCategory() != null ? t.getCategory().getName() : null)
                .description(t.getDescription())
                .date(t.getDate())
                .receiptImageUrl(t.getReceiptImageUrl())
                .build();
    }
}
