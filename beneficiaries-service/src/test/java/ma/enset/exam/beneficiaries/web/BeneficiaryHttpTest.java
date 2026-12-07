package ma.enset.exam.beneficiaries.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import ma.enset.exam.beneficiaries.command.PersonType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BeneficiaryHttpTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createThenReadThroughQuerySide() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "nom", "Bennani",
                "prenom", "Omar",
                "rib", "230780000555000000009973",
                "type", PersonType.PHYSIQUE.name()
        ));

        String response = mockMvc.perform(post("/commands/beneficiaries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.beneficiaryId").isNotEmpty())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String id = objectMapper.readTree(response).get("beneficiaryId").asText();

        mockMvc.perform(get("/queries/beneficiaries/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Bennani"))
                .andExpect(jsonPath("$.rib").value("230780000555000000009973"))
                .andExpect(jsonPath("$.type").value("PHYSIQUE"));
    }

    @Test
    void rejectsInvalidRibOverHttp() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "nom", "Bennani",
                "prenom", "Omar",
                "rib", "123",
                "type", "MORALE"
        ));

        mockMvc.perform(post("/commands/beneficiaries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }
}
