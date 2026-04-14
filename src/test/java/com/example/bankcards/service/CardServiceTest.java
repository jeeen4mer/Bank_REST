package com.example.bankcards.service;

import com.example.bankcards.dto.CreateCardRequest;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.util.CryptoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CardServiceTest {

    @Mock
    private CardRepository cardRepository;
    @Mock
    private UserService userService;
    @Mock
    private CryptoService cryptoService;
    @InjectMocks
    private CardService cardService;

    @Test
    void createCardSuccess() {
        User user = new User();
        user.setId(1L);
        when(userService.getById(1L)).thenReturn(user);
        when(cryptoService.encrypt("1111222233334444")).thenReturn("enc");
        when(cardRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        CreateCardRequest request = new CreateCardRequest(
                "1111222233334444",
                "Test User",
                LocalDate.now().plusYears(2),
                BigDecimal.valueOf(1500),
                1L
        );
        cardService.create(request);
    }
}
