package de.portfolio.banking.common;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class IbanTest {

    @ParameterizedTest
    @ValueSource(strings = {
            "DE89370400440532013000",
            "DE89 3704 0044 0532 0130 00",
            "de89370400440532013000",
            "GB82WEST12345698765432"
    })
    void acceptsValidIbans(String iban) {
        assertThat(Iban.isValid(iban)).isTrue();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "DE88370400440532013000",   // falsche Prüfziffer
            "DE8937040044053201300",    // eine Stelle zu kurz
            "DE89-3704-0044",           // ungültige Zeichen
            "1234567890"
    })
    void rejectsInvalidIbans(String iban) {
        assertThat(Iban.isValid(iban)).isFalse();
    }

    @Test
    void generatesGermanIbanWithCorrectCheckDigits() {
        assertThat(Iban.german("37040044", "0532013000")).isEqualTo("DE89370400440532013000");
    }

    @Test
    void generatedIbansAreValid() {
        assertThat(Iban.isValid(Iban.german("50010517", "0000000001"))).isTrue();
    }

    @Test
    void rejectsMalformedBankCode() {
        assertThatThrownBy(() -> Iban.german("123", "0532013000"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
