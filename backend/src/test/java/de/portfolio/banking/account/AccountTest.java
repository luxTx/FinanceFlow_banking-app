package de.portfolio.banking.account;

import de.portfolio.banking.common.BankingExceptions.InsufficientFundsException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AccountTest {

    private final Account account = new Account("DE89370400440532013000", "Erika", new BigDecimal("100.00"));

    @Test
    void withdrawReducesBalance() {
        account.withdraw(new BigDecimal("30.50"));
        assertThat(account.getBalance()).isEqualByComparingTo("69.50");
    }

    @Test
    void withdrawAllowsExactBalance() {
        account.withdraw(new BigDecimal("100.00"));
        assertThat(account.getBalance()).isEqualByComparingTo("0");
    }

    @Test
    void withdrawRejectsOverdraft() {
        assertThatThrownBy(() -> account.withdraw(new BigDecimal("100.01")))
                .isInstanceOf(InsufficientFundsException.class);
        assertThat(account.getBalance()).isEqualByComparingTo("100.00");
    }

    @Test
    void depositIncreasesBalance() {
        account.deposit(new BigDecimal("0.01"));
        assertThat(account.getBalance()).isEqualByComparingTo("100.01");
    }

    @Test
    void rejectsNonPositiveAmounts() {
        assertThatThrownBy(() -> account.deposit(BigDecimal.ZERO)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> account.withdraw(new BigDecimal("-1"))).isInstanceOf(IllegalArgumentException.class);
    }
}
