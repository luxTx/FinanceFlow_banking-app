package de.portfolio.banking.transfer;

import de.portfolio.banking.account.Account;
import de.portfolio.banking.account.AccountRepository;
import de.portfolio.banking.common.BankingExceptions.AccountNotFoundException;
import de.portfolio.banking.common.BankingExceptions.TransferValidationException;
import de.portfolio.banking.common.Iban;
import de.portfolio.banking.transfer.TransferDtos.TransferRequest;
import de.portfolio.banking.transfer.TransferDtos.TransferResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class TransferService {

    private final AccountRepository accountRepository;
    private final TransferRepository transferRepository;

    public TransferService(AccountRepository accountRepository, TransferRepository transferRepository) {
        this.accountRepository = accountRepository;
        this.transferRepository = transferRepository;
    }

    /**
     * Validiert und bucht eine Überweisung atomar: Belastung, Gutschrift und Buchungssatz
     * werden gemeinsam committet oder gemeinsam zurückgerollt.
     */
    @Transactional
    public TransferResponse execute(TransferRequest request) {
        String sourceIban = Iban.normalize(request.sourceIban());
        String targetIban = Iban.normalize(request.targetIban());
        BigDecimal amount = validateAmount(request.amount());

        if (!Iban.isValid(sourceIban)) {
            throw new TransferValidationException("Ungültige Quell-IBAN: " + sourceIban);
        }
        if (!Iban.isValid(targetIban)) {
            throw new TransferValidationException("Ungültige Ziel-IBAN: " + targetIban);
        }
        if (sourceIban.equals(targetIban)) {
            throw new TransferValidationException("Quell- und Zielkonto dürfen nicht identisch sein");
        }

        // Feste Sperr-Reihenfolge (alphabetisch nach IBAN) verhindert Deadlocks,
        // wenn zwei Überweisungen gleichzeitig in entgegengesetzter Richtung laufen.
        boolean sourceFirst = sourceIban.compareTo(targetIban) < 0;
        Account first = lock(sourceFirst ? sourceIban : targetIban);
        Account second = lock(sourceFirst ? targetIban : sourceIban);
        Account source = sourceFirst ? first : second;
        Account target = sourceFirst ? second : first;

        source.withdraw(amount);
        target.deposit(amount);

        String reference = request.reference() == null ? null : request.reference().trim();
        Transfer transfer = transferRepository.save(new Transfer(sourceIban, targetIban, amount, reference));
        return TransferResponse.from(transfer);
    }

    @Transactional(readOnly = true)
    public List<TransferResponse> findAll(String iban) {
        List<Transfer> transfers = (iban == null || iban.isBlank())
                ? transferRepository.findAllByOrderByBookedAtDescIdDesc()
                : transferRepository.findBySourceIbanOrTargetIbanOrderByBookedAtDescIdDesc(
                        Iban.normalize(iban), Iban.normalize(iban));
        return transfers.stream().map(TransferResponse::from).toList();
    }

    private Account lock(String iban) {
        return accountRepository.findByIbanForUpdate(iban)
                .orElseThrow(() -> new AccountNotFoundException(iban));
    }

    private static BigDecimal validateAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new TransferValidationException("Betrag muss größer als 0 sein");
        }
        if (amount.stripTrailingZeros().scale() > 2) {
            throw new TransferValidationException("Betrag darf höchstens 2 Nachkommastellen haben");
        }
        return amount.setScale(2);
    }
}
