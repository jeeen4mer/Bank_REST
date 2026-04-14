package com.example.bankcards.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateCardRequest(
        @NotBlank @Pattern(regexp = "\\d{16}") String cardNumber,
        @NotBlank @Size(max = 100) String holder,
        @NotNull LocalDate expiryDate,
        @NotNull @DecimalMin("0.00") BigDecimal initialBalance,
        @NotNull Long ownerId
) {
}
