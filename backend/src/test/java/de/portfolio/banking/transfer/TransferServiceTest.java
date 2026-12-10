package de.portfolio.banking.transfer;

import de.portfolio.banking.account.Account;
import de.portfolio.banking.account.AccountRepository;
import de.portfolio.banking.common.BankingExceptions.AccountNotFoundException;
import de.portfolio.banking.common.BankingExceptions.InsufficientFundsException;
import de.portfolio.banking.common.BankingExceptions.TransferValidationException;
import de.portfolio.banking.common.Iban;
import de.portfolio.banking.transfer.TransferDtos.TransferRequest;
import de.portfolio.banking.transfer.TransferDtos.TransferResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    private static final String IBAN_A = Iban.german("50010517", "0000000001");
    private static final String IBAN_B = Iban.german("50010517", "0000000002");

    @Mock
    private AccountRepository accountRepository;
    @Mock
    private TransferRepository transferRepository;

    private TransferService service;
    private Account accountA;
    private Account accountB;

    @BeforeEach
    void setUp() {
        service = new TransferService(accountRepository, transferRepository);
        accountA = new Account(IBAN_A, "Erika", new BigDecimal("100.00"));
        accountB = new Account(IBAN_B, "Max", new BigDecimal("50.00"));
    }

    private void stubAccounts() {
        when(accountRepository.findByIbanForUpdate(IBAN_A)).thenReturn(Optional.of(accountA));
        when(accountRepository.findByIbanForUpdate(IBAN_B)).thenReturn(Optional.of(accountB));
    }

    @Test
    void booksTransferAndUpdatesBothBalances() {
        stubAccounts();
        when(transferRepository.save(any(Transfer.class))).thenAnswer(inv -> inv.getArgument(0));

        TransferResponse result = service.execute(
                new TransferRequest(IBAN_A, IBAN_B, new BigDecimal("40.25"), " Miete "));

        assertThat(accountA.getBalance()).isEqualByComparingTo("59.75");
        assertThat(accountB.getBalance()).isEqualByComparingTo("90.25");
        assertThat(result.amount()).isEqualByComparingTo("40.25");
        assertThat(result.reference()).isEqualTo("Miete");
    }

    @Test
    void locksAccountsInDeterministicOrderRegardlessOfDirection() {
        stubAccounts();
        when(transferRepository.save(any(Transfer.class))).thenAnswer(inv -> inv.getArgument(0));

        service.execute(new TransferRequest(IBAN_B, IBAN_A, new BigDecimal("10.00"), null));

        String lower = IBAN_A.compareTo(IBAN_B) < 0 ? IBAN_A : IBAN_B;
        String higher = lower.equals(IBAN_A) ? IBAN_B : IBAN_A;
        InOrder order = inOrder(accountRepository);
        order.verify(accountRepository).findByIbanForUpdate(lower);
        order.verify(accountRepository).findByIbanForUpdate(higher);
        assertThat(accountB.getBalance()).isEqualByComparingTo("40.00");
        assertThat(accountA.getBalance()).isEqualByComparingTo("110.00");
    }

    @Test
    void normalizesIbanInput() {
        stubAccounts();
        when(transferRepository.save(any(Transfer.class))).thenAnswer(inv -> inv.getArgument(0));
        String spaced = IBAN_A.toLowerCase().replaceAll("(.{4})", "$1 ");

        TransferResponse result = service.execute(new TransferRequest(spaced, IBAN_B, BigDecimal.ONE, null));

        assertThat(result.sourceIban()).isEqualTo(IBAN_A);
    }

    @Test
    void rejectsInsufficientFundsWithoutSaving() {
        stubAccounts();

        assertThatThrownBy(() -> service.execute(
                new TransferRequest(IBAN_A, IBAN_B, new BigDecimal("100.01"), null)))
                .isInstanceOf(InsufficientFundsException.class);

        verify(transferRepository, never()).save(any());
        assertThat(accountB.getBalance()).isEqualByComparingTo("50.00");
    }

    @Test
    void rejectsSameSourceAndTarget() {
        assertThatThrownBy(() -> service.execute(
                new TransferRequest(IBAN_A, IBAN_A, BigDecimal.TEN, null)))
                .isInstanceOf(TransferValidationException.class)
                .hasMessageContaining("identisch");
        verifyNoInteractions(accountRepository, transferRepository);
    }

    @Test
    void rejectsInvalidIban() {
        assertThatThrownBy(() -> service.execute(
                new TransferRequest("DE00123", IBAN_B, BigDecimal.TEN, null)))
                .isInstanceOf(TransferValidationException.class)
                .hasMessageContaining("Quell-IBAN");
        verifyNoInteractions(accountRepository);
    }

    @Test
    void rejectsAmountWithMoreThanTwoDecimals() {
        assertThatThrownBy(() -> service.execute(
                new TransferRequest(IBAN_A, IBAN_B, new BigDecimal("1.001"), null)))
                .isInstanceOf(TransferValidationException.class);
    }

    @Test
    void rejectsNonPositiveAmount() {
        assertThatThrownBy(() -> service.execute(
                new TransferRequest(IBAN_A, IBAN_B, BigDecimal.ZERO, null)))
                .isInstanceOf(TransferValidationException.class);
    }

    @Test
    void throwsWhenAccountDoesNotExist() {
        // lenient: je nach Sperr-Reihenfolge wird Konto A evtl. gar nicht mehr abgefragt
        lenient().when(accountRepository.findByIbanForUpdate(IBAN_A)).thenReturn(Optional.of(accountA));
        when(accountRepository.findByIbanForUpdate(IBAN_B)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.execute(
                new TransferRequest(IBAN_A, IBAN_B, BigDecimal.TEN, null)))
                .isInstanceOf(AccountNotFoundException.class);
        assertThat(accountA.getBalance()).isEqualByComparingTo("100.00");
    }
}
