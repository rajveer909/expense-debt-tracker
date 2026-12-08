package com.example.expensebackend.controller;

import com.example.expensebackend.model.Category;
import com.example.expensebackend.repository.CategoryRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryRepository categoryRepository;

    public CategoryController(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    private String getUserId() {
        return (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @PostMapping
    public ResponseEntity<Category> createCategory(@Valid @RequestBody Category category) {
        category.setUserId(getUserId());
        Category saved = categoryRepository.save(category);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping
    public ResponseEntity<List<Category>> getAllCategories(@RequestParam(required = false) String type) {
        String userId = getUserId();
        List<Category> categories;
        if (type != null && !type.isEmpty()) {
            categories = categoryRepository.findByUserIdAndType(userId, type.toUpperCase());
        } else {
            categories = categoryRepository.findByUserId(userId);
        }
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Category> getCategoryById(@PathVariable String id) {
        Optional<Category> category = categoryRepository.findByIdAndUserId(id, getUserId());
        return category.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Category> updateCategory(@PathVariable String id, @Valid @RequestBody Category categoryDetails) {
        Optional<Category> optionalCategory = categoryRepository.findByIdAndUserId(id, getUserId());
        if (optionalCategory.isPresent()) {
            Category existing = optionalCategory.get();
            existing.setName(categoryDetails.getName());
            existing.setType(categoryDetails.getType());
            existing.setIcon(categoryDetails.getIcon());
            existing.setColor(categoryDetails.getColor());
            Category saved = categoryRepository.save(existing);
            return ResponseEntity.ok(saved);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable String id) {
        Optional<Category> optionalCategory = categoryRepository.findByIdAndUserId(id, getUserId());
        if (optionalCategory.isPresent()) {
            categoryRepository.delete(optionalCategory.get());
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
