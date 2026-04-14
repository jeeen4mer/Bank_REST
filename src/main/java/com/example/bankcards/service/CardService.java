package com.example.bankcards.service;

import com.example.bankcards.dto.BalanceResponse;
import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.dto.CreateCardRequest;
import com.example.bankcards.dto.UpdateCardRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.ApiException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.util.CardMaskUtil;
import com.example.bankcards.util.CryptoService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class CardService {

    private final CardRepository cardRepository;
    private final UserService userService;
    private final CryptoService cryptoService;

    public CardService(CardRepository cardRepository, UserService userService, CryptoService cryptoService) {
        this.cardRepository = cardRepository;
        this.userService = userService;
        this.cryptoService = cryptoService;
    }

    public CardResponse create(CreateCardRequest request) {
        if (request.expiryDate().isBefore(LocalDate.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Expiry date must be in the future");
        }
        User owner = userService.getById(request.ownerId());
        Card card = new Card();
        card.setEncryptedNumber(cryptoService.encrypt(request.cardNumber()));
        card.setMaskedNumber(CardMaskUtil.mask(request.cardNumber()));
        card.setHolder(request.holder());
        card.setExpiryDate(request.expiryDate());
        card.setBalance(request.initialBalance());
        card.setStatus(CardStatus.ACTIVE);
        card.setOwner(owner);
        return toResponse(cardRepository.save(card));
    }

    public Page<CardResponse> listAll(Pageable pageable) {
        return cardRepository.findAll(pageable).map(this::toResponse);
    }

    public CardResponse getById(Long id) {
        Card card = cardRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Card not found"));
        refreshStatus(card);
        return toResponse(cardRepository.save(card));
    }

    public CardResponse updateStatus(Long cardId, CardStatus status) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Card not found"));
        card.setStatus(status);
        return toResponse(cardRepository.save(card));
    }

    public CardResponse updateCard(Long cardId, UpdateCardRequest request) {
        if (request.expiryDate().isBefore(LocalDate.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Expiry date must be in the future");
        }
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Card not found"));
        User owner = userService.getById(request.ownerId());
        card.setEncryptedNumber(cryptoService.encrypt(request.cardNumber()));
        card.setMaskedNumber(CardMaskUtil.mask(request.cardNumber()));
        card.setHolder(request.holder());
        card.setExpiryDate(request.expiryDate());
        card.setBalance(request.balance());
        card.setOwner(owner);
        refreshStatus(card);
        return toResponse(cardRepository.save(card));
    }

    public void delete(Long cardId) {
        if (!cardRepository.existsById(cardId)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Card not found");
        }
        cardRepository.deleteById(cardId);
    }

    public Page<CardResponse> listUserCards(String username, CardStatus status, String query, Pageable pageable) {
        User user = userService.getByUsername(username);
        Page<Card> page = status == null
                ? cardRepository.findByOwnerAndMaskedNumberContainingIgnoreCase(user, query, pageable)
                : cardRepository.findByOwnerAndStatusAndMaskedNumberContainingIgnoreCase(user, status, query, pageable);
        return page.map(card -> {
            refreshStatus(card);
            return toResponse(card);
        });
    }

    public BalanceResponse getBalance(String username, Long cardId) {
        Card card = getOwnedCard(username, cardId);
        refreshStatus(card);
        return new BalanceResponse(card.getId(), card.getBalance());
    }

    public CardResponse requestBlock(String username, Long cardId) {
        Card card = getOwnedCard(username, cardId);
        card.setStatus(CardStatus.BLOCKED);
        return toResponse(cardRepository.save(card));
    }

    public Card getOwnedCard(String username, Long cardId) {
        User user = userService.getByUsername(username);
        Card card = cardRepository.findByIdAndOwner(cardId, user)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Card not found for user"));
        refreshStatus(card);
        if (card.getStatus() == CardStatus.EXPIRED) {
            cardRepository.save(card);
        }
        return card;
    }

    private void refreshStatus(Card card) {
        if (card.getExpiryDate().isBefore(LocalDate.now())) {
            card.setStatus(CardStatus.EXPIRED);
        }
    }

    private CardResponse toResponse(Card card) {
        return new CardResponse(
                card.getId(),
                card.getMaskedNumber(),
                card.getHolder(),
                card.getExpiryDate(),
                card.getStatus(),
                card.getBalance(),
                card.getOwner().getId()
        );
    }
}
