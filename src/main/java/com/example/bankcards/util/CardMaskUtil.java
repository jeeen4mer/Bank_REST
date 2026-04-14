package com.example.bankcards.util;

public final class CardMaskUtil {

    private CardMaskUtil() {
    }

    public static String mask(String cardNumber) {
        String normalized = cardNumber.replaceAll("\\s+", "");
        String last4 = normalized.substring(normalized.length() - 4);
        return "**** **** **** " + last4;
    }
}
