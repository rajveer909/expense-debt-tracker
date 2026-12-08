package com.example.expensebackend.controller;

import com.example.expensebackend.model.Debt;
import com.example.expensebackend.repository.DebtRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/debts")
public class DebtController {

    private final DebtRepository debtRepository;

    public DebtController(DebtRepository debtRepository) {
        this.debtRepository = debtRepository;
    }

    private String getUserId() {
        return (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @PostMapping
    public ResponseEntity<Debt> addDebt(@Valid @RequestBody Debt debt) {
        debt.setUserId(getUserId());
        Debt saved = debtRepository.save(debt);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping
    public ResponseEntity<List<Debt>> getDebts(@RequestParam(required = false) String friendId) {
        String userId = getUserId();
        List<Debt> debts;
        if (friendId != null && !friendId.isEmpty()) {
            debts = debtRepository.findByFriendIdAndUserId(friendId, userId);
        } else {
            debts = debtRepository.findByUserId(userId);
        }
        return ResponseEntity.ok(debts);
    }

    @PutMapping("/{id}/settle")
    public ResponseEntity<Debt> settleDebt(@PathVariable String id) {
        Optional<Debt> optionalDebt = debtRepository.findById(id);
        if (optionalDebt.isPresent()) {
            Debt existing = optionalDebt.get();
            if (existing.getUserId().equals(getUserId())) {
                existing.setSettled(true);
                return ResponseEntity.ok(debtRepository.save(existing));
            }
        }
        return ResponseEntity.notFound().build();
    }
}
