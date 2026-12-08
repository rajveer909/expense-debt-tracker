package com.example.expensebackend.controller;

import com.example.expensebackend.model.Friend;
import com.example.expensebackend.model.Debt;
import com.example.expensebackend.repository.FriendRepository;
import com.example.expensebackend.repository.DebtRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/friends")
public class FriendController {

    private final FriendRepository friendRepository;
    private final DebtRepository debtRepository;

    public FriendController(FriendRepository friendRepository, DebtRepository debtRepository) {
        this.friendRepository = friendRepository;
        this.debtRepository = debtRepository;
    }

    private String getUserId() {
        return (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @PostMapping
    public ResponseEntity<Friend> addFriend(@Valid @RequestBody Friend friend) {
        friend.setUserId(getUserId());
        friend.setBalance(0.0);
        Friend saved = friendRepository.save(friend);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping
    public ResponseEntity<List<Friend>> getFriends() {
        String userId = getUserId();
        List<Friend> friends = friendRepository.findByUserId(userId);
        
        // Calculate real-time balances from Debts
        for (Friend f : friends) {
            double balance = 0.0;
            List<Debt> friendDebts = debtRepository.findByFriendIdAndUserId(f.getId(), userId);
            for (Debt d : friendDebts) {
                if (!d.isSettled()) {
                    if ("LENT".equalsIgnoreCase(d.getType()) || "REPAYMENT_SENT".equalsIgnoreCase(d.getType())) {
                        balance += d.getAmount(); // Owed to user
                    } else if ("BORROWED".equalsIgnoreCase(d.getType()) || "REPAYMENT_RECEIVED".equalsIgnoreCase(d.getType())) {
                        balance -= d.getAmount(); // User owes them
                    }
                }
            }
            f.setBalance(balance);
        }
        
        return ResponseEntity.ok(friends);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFriend(@PathVariable String id) {
        Optional<Friend> optionalFriend = friendRepository.findByIdAndUserId(id, getUserId());
        if (optionalFriend.isPresent()) {
            friendRepository.delete(optionalFriend.get());
            // Optionally delete associated debts here if needed
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
