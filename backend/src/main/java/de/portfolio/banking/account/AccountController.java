package de.portfolio.banking.account;

import de.portfolio.banking.account.AccountDtos.AccountResponse;
import de.portfolio.banking.account.AccountDtos.CreateAccountRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@Tag(name = "Konten")
public class AccountController {

    private final AccountService service;

    public AccountController(AccountService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Konto anlegen", description = "Erzeugt ein Konto mit automatisch generierter, gültiger IBAN.")
    @ApiResponse(responseCode = "201", description = "Konto angelegt")
    @ApiResponse(responseCode = "400", description = "Validierungsfehler")
    public ResponseEntity<AccountResponse> create(@Valid @RequestBody CreateAccountRequest request) {
        AccountResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/accounts/" + created.iban())).body(created);
    }

    @GetMapping
    @Operation(summary = "Alle Konten auflisten")
    public List<AccountResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{iban}")
    @Operation(summary = "Konto per IBAN abrufen")
    @ApiResponse(responseCode = "404", description = "Konto nicht gefunden")
    public AccountResponse findByIban(@PathVariable String iban) {
        return service.findByIban(iban);
    }
}
