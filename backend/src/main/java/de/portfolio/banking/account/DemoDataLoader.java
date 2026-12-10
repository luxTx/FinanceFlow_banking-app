package de.portfolio.banking.account;

import de.portfolio.banking.account.AccountDtos.CreateAccountRequest;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Legt beim Start zwei Demo-Konten an (nicht im Test-Profil). */
@Component
@Profile("!test")
class DemoDataLoader implements CommandLineRunner {

    private final AccountService accountService;

    DemoDataLoader(AccountService accountService) {
        this.accountService = accountService;
    }

    @Override
    public void run(String... args) {
        accountService.create(new CreateAccountRequest("Erika Mustermann", new BigDecimal("2500.00")));
        accountService.create(new CreateAccountRequest("Max Mustermann", new BigDecimal("800.00")));
    }
}
