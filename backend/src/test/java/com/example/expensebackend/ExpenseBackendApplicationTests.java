package com.example.expensebackend;

import com.example.expensebackend.dto.SummaryResponse;
import com.example.expensebackend.dto.TypeTotal;
import com.example.expensebackend.repository.TransactionRepository;
import com.example.expensebackend.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class ExpenseBackendApplicationTests {

    @Test
    void testSummaryCalculation() {
        TransactionRepository repository = Mockito.mock(TransactionRepository.class);
        TransactionService service = new TransactionService(repository);

        TypeTotal incomeTotal = new TypeTotal();
        incomeTotal.set_id("INCOME");
        incomeTotal.setTotal(5000.0);
        
        TypeTotal expenseTotal = new TypeTotal();
        expenseTotal.set_id("EXPENSE");
        expenseTotal.setTotal(1400.0);

        when(repository.getSummaryByUserId("test-user-id")).thenReturn(Arrays.asList(incomeTotal, expenseTotal));

        SummaryResponse summary = service.getSummary("test-user-id");

        assertEquals(5000.0, summary.getTotalIncome());
        assertEquals(1400.0, summary.getTotalExpense());
        assertEquals(3600.0, summary.getBalance());
    }
}