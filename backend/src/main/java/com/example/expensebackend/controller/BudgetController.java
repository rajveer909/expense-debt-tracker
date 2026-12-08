package com.example.expensebackend.controller;

import com.example.expensebackend.model.Budget;
import com.example.expensebackend.repository.BudgetRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/budgets")
public class BudgetController {

    private final BudgetRepository budgetRepository;

    public BudgetController(BudgetRepository budgetRepository) {
        this.budgetRepository = budgetRepository;
    }

    private String getUserId() {
        return (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @PostMapping
    public ResponseEntity<Budget> createBudget(@Valid @RequestBody Budget budget) {
        budget.setUserId(getUserId());
        if (budget.getCategoryId() == null || budget.getCategoryId().isEmpty()) {
            budget.setCategoryId(budget.getCategoryName());
        }

        // Check for duplicate by categoryName
        Optional<Budget> existing = budgetRepository.findByUserIdAndCategoryName(
                budget.getUserId(), budget.getCategoryName());
        
        if (existing.isPresent()) {
            // Overwrite existing budget amount
            Budget b = existing.get();
            b.setAmount(budget.getAmount());
            if (budget.getMonthYear() != null) {
                b.setMonthYear(budget.getMonthYear());
            }
            return ResponseEntity.ok(budgetRepository.save(b));
        }

        Budget saved = budgetRepository.save(budget);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping
    public ResponseEntity<List<Budget>> getBudgets(@RequestParam(required = false) String monthYear) {
        String userId = getUserId();
        List<Budget> budgets;
        if (monthYear != null && !monthYear.isEmpty()) {
            budgets = budgetRepository.findByUserIdAndMonthYear(userId, monthYear);
        } else {
            budgets = budgetRepository.findByUserId(userId);
        }
        return ResponseEntity.ok(budgets);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Budget> updateBudget(@PathVariable String id, @Valid @RequestBody Budget budgetDetails) {
        Optional<Budget> optionalBudget = budgetRepository.findByIdAndUserId(id, getUserId());
        if (optionalBudget.isPresent()) {
            Budget existing = optionalBudget.get();
            existing.setAmount(budgetDetails.getAmount());
            existing.setMonthYear(budgetDetails.getMonthYear());
            existing.setCategoryId(budgetDetails.getCategoryId());
            existing.setCategoryName(budgetDetails.getCategoryName());
            return ResponseEntity.ok(budgetRepository.save(existing));
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBudget(@PathVariable String id) {
        Optional<Budget> optionalBudget = budgetRepository.findByIdAndUserId(id, getUserId());
        if (optionalBudget.isPresent()) {
            budgetRepository.delete(optionalBudget.get());
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
