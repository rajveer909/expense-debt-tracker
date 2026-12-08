package com.example.expensebackend.repository;

import com.example.expensebackend.model.Transaction;
import com.example.expensebackend.dto.TypeTotal;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends MongoRepository<Transaction, String> {
    List<Transaction> findByUserId(String userId);
    Optional<Transaction> findByIdAndUserId(String id, String userId);
    boolean existsByIdAndUserId(String id, String userId);

    @Aggregation(pipeline = {
        "{ '$match': { 'userId': ?0 } }",
        "{ '$group': { '_id': '$type', 'total': { '$sum': '$amount' } } }"
    })
    List<TypeTotal> getSummaryByUserId(String userId);
}
