package com.lifeos.service;

import com.lifeos.model.Transaction;
import com.lifeos.model.TransactionType;
import com.lifeos.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class FinanceService {

    private final TransactionRepository repo;

    public FinanceService(TransactionRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<Transaction> getAllTransactions() {
        return repo.findAllByOrderByTransactionDateDescCreatedAtDesc();
    }

    public Transaction createTransaction(String title, BigDecimal amount, TransactionType type,
                                         String category, LocalDate transactionDate) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Transaction title must not be empty.");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be a positive number.");
        }
        Transaction t = new Transaction();
        t.setTitle(title.trim());
        t.setAmount(amount);
        t.setType(type);
        t.setCategory(category != null ? category.trim() : null);
        t.setTransactionDate(transactionDate != null ? transactionDate : LocalDate.now());
        return repo.save(t);
    }

    public boolean deleteTransaction(Long id) {
        if (id == null || !repo.existsById(id)) return false;
        repo.deleteById(id);
        return true;
    }

    @Transactional(readOnly = true)
    public BigDecimal calculateTotalIncome() {
        return repo.sumAmountByType(TransactionType.INCOME);
    }

    @Transactional(readOnly = true)
    public BigDecimal calculateTotalExpenses() {
        return repo.sumAmountByType(TransactionType.EXPENSE);
    }

    @Transactional(readOnly = true)
    public BigDecimal calculateNetBalance() {
        return calculateTotalIncome().subtract(calculateTotalExpenses());
    }
}
