package de.portfolio.banking.account;

import de.portfolio.banking.account.AccountDtos.AccountResponse;
import de.portfolio.banking.account.AccountDtos.CreateAccountRequest;
import de.portfolio.banking.common.BankingExceptions.AccountNotFoundException;
import de.portfolio.banking.common.Iban;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.List;

@Service
public class AccountService {

    /** Fiktive Bankleitzahl der Demo-Bank. */
    static final String BANK_CODE = "50010517";
    private static final int MAX_IBAN_ATTEMPTS = 10;

    private final AccountRepository repository;
    private final SecureRandom random = new SecureRandom();

    public AccountService(AccountRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public AccountResponse create(CreateAccountRequest request) {
        Account account = new Account(generateUniqueIban(), request.ownerName().trim(), request.initialDeposit());
        return AccountResponse.from(repository.save(account));
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> findAll() {
        return repository.findAll().stream().map(AccountResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public AccountResponse findByIban(String iban) {
        String normalized = Iban.normalize(iban);
        return repository.findByIban(normalized)
                .map(AccountResponse::from)
                .orElseThrow(() -> new AccountNotFoundException(normalized));
    }

    private String generateUniqueIban() {
        for (int i = 0; i < MAX_IBAN_ATTEMPTS; i++) {
            String accountNumber = String.format("%010d", random.nextLong(10_000_000_000L));
            String iban = Iban.german(BANK_CODE, accountNumber);
            if (!repository.existsByIban(iban)) {
                return iban;
            }
        }
        throw new IllegalStateException("Konnte keine freie IBAN erzeugen");
    }
}
