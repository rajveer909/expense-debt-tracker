package com.example.expensebackend.repository;

import com.example.expensebackend.model.Category;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends MongoRepository<Category, String> {
    List<Category> findByUserId(String userId);
    List<Category> findByUserIdAndType(String userId, String type);
    Optional<Category> findByIdAndUserId(String id, String userId);
}
