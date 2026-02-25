package com.example.bankcards.util;

public final class CardMaskUtil {

    private CardMaskUtil() {
    }

    public static String maskLast4(String last4) {
        if (last4 == null) {
            return "**** **** **** ****";
        }
        String cleaned = last4.trim();
        if (cleaned.length() != 4) {
            return "**** **** **** ****";
        }
        return "**** **** **** " + cleaned;
    }
}
