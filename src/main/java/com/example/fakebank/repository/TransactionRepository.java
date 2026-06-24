package com.example.fakebank.repository;

import com.example.fakebank.entity.BankTransaction;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<BankTransaction, Long> {

    List<BankTransaction> findAllByAccountOwnerIdOrderByCreatedAtDesc(Long ownerId);

    List<BankTransaction> findAllByAccountIdAndAccountOwnerIdOrderByCreatedAtDesc(Long accountId, Long ownerId);
}
