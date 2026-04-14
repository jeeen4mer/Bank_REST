package com.example.bankcards.repository;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CardRepository extends JpaRepository<Card, Long> {
    Optional<Card> findByIdAndOwner(Long id, User owner);
    Page<Card> findByOwnerAndStatusAndMaskedNumberContainingIgnoreCase(User owner, CardStatus status, String maskedNumber, Pageable pageable);
    Page<Card> findByOwnerAndMaskedNumberContainingIgnoreCase(User owner, String maskedNumber, Pageable pageable);
}
