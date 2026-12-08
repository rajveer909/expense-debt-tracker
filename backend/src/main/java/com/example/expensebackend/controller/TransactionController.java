package com.example.expensebackend.controller;

import com.example.expensebackend.dto.SummaryResponse;
import com.example.expensebackend.dto.MonthlyData;
import com.example.expensebackend.dto.CategoryData;
import com.example.expensebackend.model.Transaction;
import com.example.expensebackend.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }
    
    private String getUserId() {
        return (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    // 1. Health check endpoint
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Expense Tracker API is running!");
    }

    // 2. Create a new transaction
    @PostMapping
    public ResponseEntity<Transaction> addTransaction(@Valid @RequestBody Transaction transaction) {
        Transaction saved = transactionService.saveTransaction(transaction, getUserId());
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // 3. Get all transactions
    @GetMapping
    public ResponseEntity<List<Transaction>> getAllTransactions() {
        List<Transaction> transactions = transactionService.getAllTransactions(getUserId());
        return ResponseEntity.ok(transactions);
    }

    // 4. Get transaction by ID
    @GetMapping("/{id}")
    public ResponseEntity<Transaction> getTransactionById(@PathVariable String id) {
        return transactionService.getTransactionById(id, getUserId())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 5. Update transaction by ID
    @PutMapping("/{id}")
    public ResponseEntity<Transaction> updateTransaction(
            @PathVariable String id,
            @Valid @RequestBody Transaction transaction) {
        return transactionService.updateTransaction(id, transaction, getUserId())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 6. Delete transaction by ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransaction(@PathVariable String id) {
        boolean deleted = transactionService.deleteTransaction(id, getUserId());
        if (deleted) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // 7. Get financial summary (total income, total expense, balance)
    @GetMapping("/summary")
    public ResponseEntity<SummaryResponse> getSummary() {
        SummaryResponse summary = transactionService.getSummary(getUserId());
        return ResponseEntity.ok(summary);
    }

    // 8. Get monthly chart data
    @GetMapping("/charts/monthly")
    public ResponseEntity<List<MonthlyData>> getMonthlyChartData() {
        List<MonthlyData> data = transactionService.getMonthlyChartData(getUserId());
        return ResponseEntity.ok(data);
    }

    // 9. Get category chart data
    @GetMapping("/charts/category")
    public ResponseEntity<List<CategoryData>> getCategoryChartData() {
        List<CategoryData> data = transactionService.getCategoryChartData(getUserId());
        return ResponseEntity.ok(data);
    }
}