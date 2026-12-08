package com.example.expensebackend.repository;

import com.example.expensebackend.model.Debt;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface DebtRepository extends MongoRepository<Debt, String> {
    List<Debt> findByUserId(String userId);
    List<Debt> findByFriendIdAndUserId(String friendId, String userId);
}
