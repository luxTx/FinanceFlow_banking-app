package de.portfolio.banking;

import com.fasterxml.jackson.databind.ObjectMapper;
import de.portfolio.banking.account.AccountDtos.AccountResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** End-to-End-Test über HTTP-Schicht, Service, JPA und H2-Datenbank. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BankingApiIntegrationTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper json;

    private AccountResponse createAccount(String owner, String deposit) throws Exception {
        String body = mvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("ownerName", owner, "initialDeposit", deposit))))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andReturn().getResponse().getContentAsString();
        return json.readValue(body, AccountResponse.class);
    }

    private AccountResponse getAccount(String iban) throws Exception {
        String body = mvc.perform(get("/api/accounts/{iban}", iban))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return json.readValue(body, AccountResponse.class);
    }

    private String transferJson(String from, String to, String amount) throws Exception {
        return json.writeValueAsString(Map.of(
                "sourceIban", from, "targetIban", to, "amount", amount, "reference", "Test"));
    }

    @Test
    void fullTransferFlow() throws Exception {
        AccountResponse a = createAccount("Erika", "100.00");
        AccountResponse b = createAccount("Max", "0");
        assertThat(a.iban()).startsWith("DE").hasSize(22);

        mvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transferJson(a.iban(), b.iban(), "25.00")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.sourceIban").value(a.iban()));

        assertThat(getAccount(a.iban()).balance()).isEqualByComparingTo("75.00");
        assertThat(getAccount(b.iban()).balance()).isEqualByComparingTo("25.00");

        mvc.perform(get("/api/transfers").param("iban", b.iban()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void insufficientFundsReturns422AndChangesNothing() throws Exception {
        AccountResponse a = createAccount("Erika", "10.00");
        AccountResponse b = createAccount("Max", "0");

        mvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transferJson(a.iban(), b.iban(), "10.01")))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.title").value("Unzureichende Deckung"));

        assertThat(getAccount(a.iban()).balance()).isEqualByComparingTo("10.00");
        assertThat(getAccount(b.iban()).balance()).isEqualByComparingTo("0");
    }

    @Test
    void invalidIbanReturns400() throws Exception {
        AccountResponse a = createAccount("Erika", "10.00");

        mvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transferJson(a.iban(), "DE00000000000000000000", "1.00")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unknownAccountReturns404() throws Exception {
        mvc.perform(get("/api/accounts/{iban}", "DE89370400440532013000"))
                .andExpect(status().isNotFound());
    }

    @Test
    void beanValidationReturnsFieldErrors() throws Exception {
        mvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ownerName\":\"\",\"initialDeposit\":-5}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.ownerName").exists())
                .andExpect(jsonPath("$.errors.initialDeposit").exists());
    }

    @Test
    void openApiDocumentationIsAvailable() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/transfers']").exists());
    }
}
