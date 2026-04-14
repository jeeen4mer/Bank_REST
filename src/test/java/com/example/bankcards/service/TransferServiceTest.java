package com.example.bankcards.service;

import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransferRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private CardService cardService;
    @Mock
    private UserService userService;
    @Mock
    private CardRepository cardRepository;
    @Mock
    private TransferRepository transferRepository;
    @InjectMocks
    private TransferService transferService;

    @Test
    void transferBetweenOwnCards() {
        Card from = new Card();
        from.setId(1L);
        from.setStatus(CardStatus.ACTIVE);
        from.setBalance(BigDecimal.valueOf(1000));

        Card to = new Card();
        to.setId(2L);
        to.setStatus(CardStatus.ACTIVE);
        to.setBalance(BigDecimal.valueOf(100));

        when(cardService.getOwnedCard("user", 1L)).thenReturn(from);
        when(cardService.getOwnedCard("user", 2L)).thenReturn(to);
        when(userService.getByUsername("user")).thenReturn(new User());
        when(transferRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        transferService.transferOwnCards("user", new TransferRequest(1L, 2L, BigDecimal.valueOf(200)));
    }
}
