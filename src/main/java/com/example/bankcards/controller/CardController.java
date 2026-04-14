package com.example.bankcards.controller;

import com.example.bankcards.dto.*;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.service.CardService;
import com.example.bankcards.service.TransferService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cards")
public class CardController {

    private final CardService cardService;
    private final TransferService transferService;

    public CardController(CardService cardService, TransferService transferService) {
        this.cardService = cardService;
        this.transferService = transferService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CardResponse> create(@Valid @RequestBody CreateCardRequest request) {
        return ResponseEntity.ok(cardService.create(request));
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<CardResponse>> listAll(Pageable pageable) {
        return ResponseEntity.ok(cardService.listAll(pageable));
    }

    @GetMapping("/admin/{cardId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CardResponse> getById(@PathVariable Long cardId) {
        return ResponseEntity.ok(cardService.getById(cardId));
    }

    @PatchMapping("/admin/{cardId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CardResponse> updateStatus(@PathVariable Long cardId,
                                                     @Valid @RequestBody UpdateCardStatusRequest request) {
        return ResponseEntity.ok(cardService.updateStatus(cardId, request.status()));
    }

    @PutMapping("/admin/{cardId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CardResponse> updateCard(@PathVariable Long cardId,
                                                   @Valid @RequestBody UpdateCardRequest request) {
        return ResponseEntity.ok(cardService.updateCard(cardId, request));
    }

    @DeleteMapping("/admin/{cardId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long cardId) {
        cardService.delete(cardId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Page<CardResponse>> myCards(Authentication authentication,
                                                      @RequestParam(required = false) CardStatus status,
                                                      @RequestParam(defaultValue = "") String query,
                                                      Pageable pageable) {
        return ResponseEntity.ok(cardService.listUserCards(authentication.getName(), status, query, pageable));
    }

    @GetMapping("/me/{cardId}/balance")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BalanceResponse> myBalance(Authentication authentication, @PathVariable Long cardId) {
        return ResponseEntity.ok(cardService.getBalance(authentication.getName(), cardId));
    }

    @PatchMapping("/me/{cardId}/block-request")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<CardResponse> blockRequest(Authentication authentication, @PathVariable Long cardId) {
        return ResponseEntity.ok(cardService.requestBlock(authentication.getName(), cardId));
    }

    @PostMapping("/me/transfers")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<TransferResponse> transfer(Authentication authentication, @Valid @RequestBody TransferRequest request) {
        return ResponseEntity.ok(transferService.transferOwnCards(authentication.getName(), request));
    }
}
