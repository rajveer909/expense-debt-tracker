package com.example.expensebackend.service;

import com.example.expensebackend.dto.SummaryResponse;
import com.example.expensebackend.dto.TypeTotal;
import com.example.expensebackend.model.Transaction;
import com.example.expensebackend.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.stream.Collectors;
import com.example.expensebackend.dto.MonthlyData;
import com.example.expensebackend.dto.CategoryData;

@Service
public class TransactionService {

    private final TransactionRepository repository;

    public TransactionService(TransactionRepository repository) {
        this.repository = repository;
    }

    public List<Transaction> getAllTransactions(String userId) {
        return repository.findByUserId(userId);
    }

    public Optional<Transaction> getTransactionById(String id, String userId) {
        return repository.findByIdAndUserId(id, userId);
    }

    public Transaction saveTransaction(Transaction transaction, String userId) {
        if (transaction.getType() != null) {
            transaction.setType(transaction.getType().toUpperCase());
        }
        transaction.setUserId(userId);
        return repository.save(transaction);
    }

    public Optional<Transaction> updateTransaction(String id, Transaction updatedTransaction, String userId) {
        return repository.findByIdAndUserId(id, userId).map(existing -> {
            if (updatedTransaction.getTitle() != null) {
                existing.setTitle(updatedTransaction.getTitle());
            }
            if (updatedTransaction.getAmount() != null) {
                existing.setAmount(updatedTransaction.getAmount());
            }
            if (updatedTransaction.getType() != null) {
                existing.setType(updatedTransaction.getType().toUpperCase());
            }
            if (updatedTransaction.getCategory() != null) {
                existing.setCategory(updatedTransaction.getCategory());
            }
            if (updatedTransaction.getDate() != null) {
                existing.setDate(updatedTransaction.getDate());
            }
            if (updatedTransaction.getNote() != null) {
                existing.setNote(updatedTransaction.getNote());
            }
            return repository.save(existing);
        });
    }

    public boolean deleteTransaction(String id, String userId) {
        if (repository.existsByIdAndUserId(id, userId)) {
            repository.deleteById(id);
            return true;
        }
        return false;
    }

    public SummaryResponse getSummary(String userId) {
        List<TypeTotal> totals = repository.getSummaryByUserId(userId);
        double totalIncome = 0.0;
        double totalExpense = 0.0;

        for (TypeTotal tt : totals) {
            if ("INCOME".equalsIgnoreCase(tt.get_id())) {
                totalIncome = tt.getTotal();
            } else if ("EXPENSE".equalsIgnoreCase(tt.get_id())) {
                totalExpense = tt.getTotal();
            }
        }

        double balance = totalIncome - totalExpense;
        return new SummaryResponse(totalIncome, totalExpense, balance);
    }

    public List<MonthlyData> getMonthlyChartData(String userId) {
        List<Transaction> transactions = repository.findByUserId(userId);
        
        // Build a continuous 6-month timeline ending at current month
        Map<String, MonthlyData> monthlyMap = new HashMap<>();
        java.time.YearMonth currentYM = java.time.YearMonth.now();
        for (int i = 5; i >= 0; i--) {
            java.time.YearMonth ym = currentYM.minusMonths(i);
            String monthKey = ym.toString(); // Format: YYYY-MM
            monthlyMap.put(monthKey, new MonthlyData(monthKey, 0.0, 0.0));
        }

        for (Transaction t : transactions) {
            if (t.getAmount() == null) continue;
            
            String month = null;
            if (t.getDate() != null && t.getDate().length() >= 7) {
                if (t.getDate().contains("-")) {
                     String[] parts = t.getDate().split("-");
                     if (parts.length >= 2) {
                         try {
                             month = parts[0] + "-" + String.format(java.util.Locale.US, "%02d", Integer.parseInt(parts[1]));
                         } catch (NumberFormatException ignored) {}
                     }
                }
            }

            if (month != null) {
                MonthlyData data = monthlyMap.get(month);
                if (data == null) {
                    data = new MonthlyData(month, 0.0, 0.0);
                }
                if ("INCOME".equalsIgnoreCase(t.getType())) {
                    data.setIncome(data.getIncome() + t.getAmount());
                } else if ("EXPENSE".equalsIgnoreCase(t.getType())) {
                    data.setExpense(data.getExpense() + t.getAmount());
                }
                monthlyMap.put(month, data);
            }
        }

        return monthlyMap.values().stream()
                .sorted((a, b) -> a.getMonth().compareTo(b.getMonth()))
                .collect(Collectors.toList());
    }

    public List<CategoryData> getCategoryChartData(String userId) {
        List<Transaction> transactions = repository.findByUserId(userId);
        Map<String, Double> categoryMap = new HashMap<>();

        for (Transaction t : transactions) {
            if ("EXPENSE".equalsIgnoreCase(t.getType()) && t.getAmount() != null) {
                String cat = (t.getCategory() != null && !t.getCategory().isEmpty()) ? t.getCategory() : "Uncategorized";
                categoryMap.put(cat, categoryMap.getOrDefault(cat, 0.0) + t.getAmount());
            }
        }

        return categoryMap.entrySet().stream()
                .map(e -> new CategoryData(e.getKey(), e.getValue()))
                .sorted((a, b) -> Double.compare(b.getAmount(), a.getAmount())) // Sort by highest expense
                .collect(Collectors.toList());
    }
}