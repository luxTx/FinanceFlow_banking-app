package de.portfolio.banking.common;

/**
 * Fachliche Ausnahmen der Banking-Domäne. Sie werden zentral im
 * {@link GlobalExceptionHandler} in RFC-7807-Antworten übersetzt.
 */
public final class BankingExceptions {

    private BankingExceptions() {
    }

    public static class AccountNotFoundException extends RuntimeException {
        public AccountNotFoundException(String iban) {
            super("Konto nicht gefunden: " + iban);
        }
    }

    public static class InsufficientFundsException extends RuntimeException {
        public InsufficientFundsException(String iban) {
            super("Unzureichende Deckung auf Konto " + iban);
        }
    }

    public static class TransferValidationException extends RuntimeException {
        public TransferValidationException(String message) {
            super(message);
        }
    }
}
