package de.portfolio.banking.transfer;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;

public final class TransferDtos {

    private TransferDtos() {
    }

    public record TransferRequest(
            @NotBlank(message = "Quell-IBAN ist erforderlich") String sourceIban,
            @NotBlank(message = "Ziel-IBAN ist erforderlich") String targetIban,

            @NotNull(message = "Betrag ist erforderlich")
            @DecimalMin(value = "0.01", message = "Betrag muss mindestens 0,01 sein")
            @Digits(integer = 15, fraction = 2, message = "Höchstens 2 Nachkommastellen")
            BigDecimal amount,

            @Size(max = 140, message = "Verwendungszweck darf höchstens 140 Zeichen haben")
            String reference) {
    }

    public record TransferResponse(
            Long id,
            String sourceIban,
            String targetIban,
            BigDecimal amount,
            String reference,
            Instant bookedAt) {

        public static TransferResponse from(Transfer t) {
            return new TransferResponse(t.getId(), t.getSourceIban(), t.getTargetIban(),
                    t.getAmount(), t.getReference(), t.getBookedAt());
        }
    }
}
