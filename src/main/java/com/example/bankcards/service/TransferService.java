package com.example.bankcards.service;

import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.dto.TransferResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.Transfer;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.ApiException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransferRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

@Service
public class TransferService {

    private final CardService cardService;
    private final UserService userService;
    private final CardRepository cardRepository;
    private final TransferRepository transferRepository;

    public TransferService(CardService cardService, UserService userService, CardRepository cardRepository, TransferRepository transferRepository) {
        this.cardService = cardService;
        this.userService = userService;
        this.cardRepository = cardRepository;
        this.transferRepository = transferRepository;
    }

    @Transactional
    public TransferResponse transferOwnCards(String username, TransferRequest request) {
        if (request.fromCardId().equals(request.toCardId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Source and destination cards must differ");
        }
        if (request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Amount must be positive");
        }

        Card from = cardService.getOwnedCard(username, request.fromCardId());
        Card to = cardService.getOwnedCard(username, request.toCardId());

        if (from.getStatus() != CardStatus.ACTIVE || to.getStatus() != CardStatus.ACTIVE) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Only active cards can be used for transfer");
        }
        if (from.getBalance().compareTo(request.amount()) < 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Insufficient balance");
        }

        from.setBalance(from.getBalance().subtract(request.amount()));
        to.setBalance(to.getBalance().add(request.amount()));
        cardRepository.save(from);
        cardRepository.save(to);

        User initiator = userService.getByUsername(username);
        Transfer transfer = new Transfer();
        transfer.setFromCard(from);
        transfer.setToCard(to);
        transfer.setAmount(request.amount());
        transfer.setCreatedAt(Instant.now());
        transfer.setInitiator(initiator);
        Transfer saved = transferRepository.save(transfer);

        return new TransferResponse(saved.getId(), from.getId(), to.getId(), saved.getAmount(), saved.getCreatedAt());
    }
}
