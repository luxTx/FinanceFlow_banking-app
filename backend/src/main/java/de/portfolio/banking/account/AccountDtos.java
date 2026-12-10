package de.portfolio.banking.account;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;

public final class AccountDtos {

    private AccountDtos() {
    }

    public record CreateAccountRequest(
            @NotBlank(message = "Name ist erforderlich")
            @Size(max = 100, message = "Name darf höchstens 100 Zeichen haben")
            String ownerName,

            @NotNull(message = "Anfangsguthaben ist erforderlich")
            @PositiveOrZero(message = "Anfangsguthaben darf nicht negativ sein")
            @Digits(integer = 15, fraction = 2, message = "Höchstens 2 Nachkommastellen")
            BigDecimal initialDeposit) {
    }

    public record AccountResponse(
            String iban,
            String ownerName,
            BigDecimal balance,
            String currency,
            Instant createdAt) {

        public static AccountResponse from(Account a) {
            return new AccountResponse(a.getIban(), a.getOwnerName(), a.getBalance(),
                    a.getCurrency(), a.getCreatedAt());
        }
    }
}
