package com.example.bankcards.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record UpdateCardRequest(
        @NotBlank @Pattern(regexp = "\\d{16}") String cardNumber,
        @NotBlank @Size(max = 100) String holder,
        @NotNull LocalDate expiryDate,
        @NotNull @DecimalMin("0.00") BigDecimal balance,
        @NotNull Long ownerId
) {
}
