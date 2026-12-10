package de.portfolio.banking.common;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * IBAN-Hilfsfunktionen nach ISO 13616 (Prüfsumme Mod-97-10).
 */
public final class Iban {

    private static final Pattern FORMAT = Pattern.compile("^[A-Z]{2}\\d{2}[A-Z0-9]{11,30}$");
    private static final int GERMAN_IBAN_LENGTH = 22;

    private Iban() {
    }

    /** Entfernt Leerzeichen und wandelt in Großbuchstaben um. */
    public static String normalize(String raw) {
        return raw == null ? "" : raw.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
    }

    public static boolean isValid(String raw) {
        String iban = normalize(raw);
        if (!FORMAT.matcher(iban).matches()) {
            return false;
        }
        if (iban.startsWith("DE") && iban.length() != GERMAN_IBAN_LENGTH) {
            return false;
        }
        return mod97(iban.substring(4) + iban.substring(0, 4)) == 1;
    }

    /**
     * Erzeugt eine gültige deutsche IBAN aus Bankleitzahl (8 Stellen) und Kontonummer (10 Stellen).
     */
    public static String german(String bankCode, String accountNumber) {
        if (!bankCode.matches("\\d{8}") || !accountNumber.matches("\\d{10}")) {
            throw new IllegalArgumentException("BLZ muss 8, Kontonummer 10 Ziffern haben");
        }
        String bban = bankCode + accountNumber;
        int checkDigits = 98 - mod97(bban + "DE00");
        return "DE" + String.format("%02d", checkDigits) + bban;
    }

    private static int mod97(String value) {
        int remainder = 0;
        for (char c : value.toCharArray()) {
            int digit = Character.isDigit(c) ? c - '0' : c - 'A' + 10;
            remainder = digit > 9 ? (remainder * 100 + digit) % 97 : (remainder * 10 + digit) % 97;
        }
        return remainder;
    }
}
