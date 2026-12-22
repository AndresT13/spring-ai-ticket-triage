package io.github.andrest13.triage;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class TriageTest {
    private static final String URL = "/api/tickets/triage";

    @Test void returnsStructuredDecision() throws Exception {
        var mvc = MockMvcBuilders.standaloneSetup(new TicketController(text -> {
            assertEquals("Sin acceso", text);
            return new Decision(Category.ACCESS, Priority.HIGH);
        })).build();
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                .content("{\"text\":\" Sin acceso \"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.category").value("ACCESS"))
            .andExpect(jsonPath("$.priority").value("HIGH"));
    }

    @Test void rejectsInvalidInputBeforeInference() throws Exception {
        var mvc = MockMvcBuilders.standaloneSetup(new TicketController(t -> fail())).build();
        for (String text : new String[]{" ", "a".repeat(2001)}) {
            mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                .content("{\"text\":\"" + text + "\"}")).andExpect(status().isBadRequest());
        }
    }

    @Test void invalidModelOutputIsNotASuccess() throws Exception {
        var mvc = MockMvcBuilders.standaloneSetup(new TicketController(t -> null)).build();
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
            .content("{\"text\":\"help\"}")).andExpect(status().isBadGateway());
        assertThrows(NullPointerException.class, () -> new Decision(null, Priority.LOW));
    }
}
