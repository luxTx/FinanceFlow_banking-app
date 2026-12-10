package de.portfolio.banking.transfer;

import de.portfolio.banking.transfer.TransferDtos.TransferRequest;
import de.portfolio.banking.transfer.TransferDtos.TransferResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/transfers")
@Tag(name = "Überweisungen")
public class TransferController {

    private final TransferService service;

    public TransferController(TransferService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Überweisung ausführen", description = "Validiert IBANs, Betrag und Deckung und bucht atomar.")
    @ApiResponse(responseCode = "201", description = "Überweisung gebucht")
    @ApiResponse(responseCode = "400", description = "Ungültige Eingaben (IBAN, Betrag, gleiches Konto)")
    @ApiResponse(responseCode = "404", description = "Konto nicht gefunden")
    @ApiResponse(responseCode = "422", description = "Unzureichende Deckung")
    public TransferResponse execute(@Valid @RequestBody TransferRequest request) {
        return service.execute(request);
    }

    @GetMapping
    @Operation(summary = "Überweisungen auflisten", description = "Optional gefiltert nach einer IBAN (als Sender oder Empfänger).")
    public List<TransferResponse> findAll(
            @Parameter(description = "IBAN-Filter") @RequestParam(required = false) String iban) {
        return service.findAll(iban);
    }
}
