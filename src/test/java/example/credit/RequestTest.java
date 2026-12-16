package example.credit;

import java.util.UUID;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class RequestTest {
    @Autowired MockMvc api;
    @Autowired ObjectMapper json;

    String submit() throws Exception {
        var response = api.perform(post("/requests").contentType("application/json").content("""
                {"customerRef":"C-42","amount":2500,"termMonths":24}
                """)).andExpect(status().isCreated()).andReturn().getResponse();
        return json.readTree(response.getContentAsString()).get("id").asText();
    }

    @Test
    void newRequestIsPending() throws Exception {
        api.perform(get("/requests/{id}", submit()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void rejectsNegativeAmounts() throws Exception {
        api.perform(post("/requests").contentType("application/json").content("""
                {"customerRef":"C-42","amount":-1,"termMonths":24}
                """)).andExpect(status().isBadRequest());
    }

    @Test
    void unknownRequestReturns404() throws Exception {
        api.perform(get("/requests/{id}", UUID.randomUUID())).andExpect(status().isNotFound());
    }

    @Test
    void approvesPendingRequest() throws Exception {
        String id = submit();
        api.perform(post("/requests/{id}/decision", id).contentType("application/json").content("""
                {"reviewer":"analyst-7","outcome":"APPROVED"}
                """)).andExpect(status().isOk());

        api.perform(get("/requests/{id}", id))
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    void recordsRejectionReason() throws Exception {
        String id = submit();
        api.perform(post("/requests/{id}/decision", id).contentType("application/json").content("""
                {"reviewer":"analyst-2","outcome":"REJECTED","reason":"Missing documentation"}
                """)).andExpect(status().isOk());

        api.perform(get("/requests/{id}/decision", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reason").value("Missing documentation"));
    }

    @Test
    void cannotReverseApproval() throws Exception {
        String id = submit();
        api.perform(post("/requests/{id}/decision", id).contentType("application/json").content("""
                {"reviewer":"analyst-7","outcome":"APPROVED"}
                """)).andExpect(status().isOk());

        api.perform(post("/requests/{id}/decision", id).contentType("application/json").content("""
                {"reviewer":"analyst-2","outcome":"REJECTED","reason":"Missing documentation"}
                """)).andExpect(status().isConflict());
    }
}
