package ma.enset.exam.transfers.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import ma.enset.exam.transfers.beneficiary.BeneficiaryCatalog;
import ma.enset.exam.transfers.command.SimulatedCoreBanking;
import ma.enset.exam.transfers.exception.UnknownBeneficiaryException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TransferHttpTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private BeneficiaryCatalog beneficiaryCatalog;

    @Test
    void normalTransferStaysPendingUntilExecuted() throws Exception {
        doNothing().when(beneficiaryCatalog).assertKnown(anyString());
        String id = create("150.50", SimulatedCoreBanking.RICH_ACCOUNT, "NORMAL");

        mockMvc.perform(get("/queries/transfers/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.amount").value(150.50));

        mockMvc.perform(post("/commands/transfers/{id}/execute", id))
                .andExpect(status().isOk());

        mockMvc.perform(get("/queries/transfers/{id}", id))
                .andExpect(jsonPath("$.status").value("EXECUTED"));

        mockMvc.perform(post("/commands/transfers/{id}/cancel", id))
                .andExpect(status().isConflict());
    }

    @Test
    void instantTransferIsExecutedAfterCommit() throws Exception {
        doNothing().when(beneficiaryCatalog).assertKnown(anyString());
        String id = create("200.00", SimulatedCoreBanking.SMALL_ACCOUNT, "INSTANTANE");

        awaitStatus(id, "EXECUTED");
        mockMvc.perform(get("/queries/transfers/{id}", id))
                .andExpect(jsonPath("$.type").value("INSTANTANE"));
    }

    @Test
    void rejectsAmountThatIsNotStrictlyAboveOneHundred() throws Exception {
        doNothing().when(beneficiaryCatalog).assertKnown(anyString());
        mockMvc.perform(post("/commands/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("100.00", SimulatedCoreBanking.RICH_ACCOUNT, "NORMAL")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void rejectsWhenSimulatedBalanceIsInsufficient() throws Exception {
        doNothing().when(beneficiaryCatalog).assertKnown(anyString());
        mockMvc.perform(post("/commands/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("300.00", SimulatedCoreBanking.SMALL_ACCOUNT, "NORMAL")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsNotFoundWhenBeneficiaryIsUnknown() throws Exception {
        doThrow(new UnknownBeneficiaryException("missing"))
                .when(beneficiaryCatalog).assertKnown("missing");

        mockMvc.perform(post("/commands/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("150.00", SimulatedCoreBanking.RICH_ACCOUNT, "NORMAL").replace("ben-1", "missing")))
                .andExpect(status().isNotFound());
    }

    private void awaitStatus(String id, String expected) throws Exception {
        String status = "";
        for (int attempt = 0; attempt < 25; attempt++) {
            String body = mockMvc.perform(get("/queries/transfers/{id}", id))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();
            status = objectMapper.readTree(body).get("status").asText();
            if (expected.equals(status)) {
                return;
            }
            Thread.sleep(100);
        }
        assertThat(status).isEqualTo(expected);
    }

    private String create(String amount, String rib, String type) throws Exception {
        String response = mockMvc.perform(post("/commands/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(amount, rib, type)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transferId").isNotEmpty())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(response).get("transferId").asText();
    }

    private String body(String amount, String rib, String type) throws Exception {
        return objectMapper.writeValueAsString(Map.of(
                "beneficiaryId", "ben-1",
                "sourceRib", rib,
                "amount", new java.math.BigDecimal(amount),
                "description", "loyer",
                "type", type
        ));
    }
}
