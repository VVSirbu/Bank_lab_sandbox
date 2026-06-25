package com.example.fakebank.repository;

import com.example.fakebank.entity.BankCard;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardRepository extends JpaRepository<BankCard, Long> {

    List<BankCard> findAllByAccountOwnerIdOrderByIdAsc(Long ownerId);

    Optional<BankCard> findByIdAndAccountOwnerId(Long id, Long ownerId);

    boolean existsByCardNumberHash(String cardNumberHash);
}
