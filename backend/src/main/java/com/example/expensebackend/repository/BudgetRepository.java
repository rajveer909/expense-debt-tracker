package com.example.expensebackend.repository;

import com.example.expensebackend.model.Budget;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional;

public interface BudgetRepository extends MongoRepository<Budget, String> {
    List<Budget> findByUserId(String userId);
    List<Budget> findByUserIdAndMonthYear(String userId, String monthYear);
    Optional<Budget> findByIdAndUserId(String id, String userId);
    Optional<Budget> findByUserIdAndMonthYearAndCategoryId(String userId, String monthYear, String categoryId);
    Optional<Budget> findByUserIdAndCategoryName(String userId, String categoryName);
}
