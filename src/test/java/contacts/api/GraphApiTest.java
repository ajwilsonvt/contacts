package contacts.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class GraphApiTest {

    private static final String PAIR = "$.links[?(@.firstId == 1 && @.secondId == 2 && @.rule == 'SHARED_PHONE')]";
    private static final String CHOICE = "{\"firstId\":2,\"secondId\":1,\"rule\":\"SHARED_PHONE\"}";

    @Autowired
    private MockMvc mvc;

    @Test
    void linksCarryReasonsAndCanBeHiddenAndRestored() throws Exception {
        mvc.perform(get("/api/graph")).andExpect(jsonPath(PAIR + ".detail").exists());
        mvc.perform(post("/api/graph/hidden").contentType(MediaType.APPLICATION_JSON).content(CHOICE))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/graph"))
                .andExpect(jsonPath(PAIR).isEmpty())
                .andExpect(jsonPath("$.hidden[0].firstId").value(1));
        mvc.perform(delete("/api/graph/hidden?firstId=1&secondId=2&rule=SHARED_PHONE"))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/graph")).andExpect(jsonPath(PAIR).isNotEmpty());
    }

    @Test
    void rulesCanBeTurnedOff() throws Exception {
        mvc.perform(put("/api/graph/rules/SHARED_PHONE").contentType(MediaType.APPLICATION_JSON)
                .content("{\"enabled\":false}")).andExpect(status().isNoContent());
        mvc.perform(get("/api/graph")).andExpect(jsonPath("$.links[?(@.rule == 'SHARED_PHONE')]").isEmpty());
    }

    @Test
    void errorsAreProblemDetailsAndResponsesCarrySecurityHeaders() throws Exception {
        mvc.perform(put("/api/graph/rules/NOPE").contentType(MediaType.APPLICATION_JSON).content("{\"enabled\":true}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("malformed_request"));
        mvc.perform(get("/api/nothing")).andExpect(status().isNotFound())
                .andExpect(header().exists("Content-Security-Policy"));
    }
}
