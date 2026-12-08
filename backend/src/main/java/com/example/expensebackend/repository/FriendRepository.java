package com.example.expensebackend.repository;

import com.example.expensebackend.model.Friend;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional;

public interface FriendRepository extends MongoRepository<Friend, String> {
    List<Friend> findByUserId(String userId);
    Optional<Friend> findByIdAndUserId(String id, String userId);
}
