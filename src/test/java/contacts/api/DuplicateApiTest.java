package contacts.api;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@RunWith(SpringRunner.class)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class DuplicateApiTest {

    @Autowired
    private MockMvc mvc;

    @Test
    public void suggestsTheSeededNearDuplicatesWithReasons() throws Exception {
        mvc.perform(get("/api/duplicates"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[0].first.id").value(1))
                .andExpect(jsonPath("$[0].second.id").value(2))
                .andExpect(jsonPath("$[0].reasons[0].signal").value("EQUIVALENT_NAME"))
                .andExpect(jsonPath("$[0].reasons[0].detail").value("Robert Alvarez ≈ Bob Alvarez"));
    }

    @Test
    public void keepBothHidesThePairWithoutChangingContacts() throws Exception {
        mvc.perform(post("/api/duplicates/dismiss").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstId\":6,\"secondId\":5}"))
                .andExpect(status().isNoContent());
        mvc.perform(post("/api/duplicates/dismiss").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstId\":5,\"secondId\":6}"))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/duplicates")).andExpect(jsonPath("$", hasSize(3)));
        mvc.perform(get("/api/contacts")).andExpect(jsonPath("$", hasSize(12)));
    }

    @Test
    public void mergeKeepsChosenValuesAndRemovesTheOther() throws Exception {
        mvc.perform(post("/api/duplicates/merge").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"keepId\":3,\"removeId\":4,\"contact\":{\"name\":\"José García\","
                                + "\"organization\":\"Harbor Clinic\",\"email\":\"jose.garcia@example.test\","
                                + "\"notes\":\"Dentist referral.\",\"tags\":[\"health\"]}}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.notes").value("Dentist referral."));
        mvc.perform(get("/api/contacts/4")).andExpect(status().isNotFound());
        mvc.perform(get("/api/duplicates")).andExpect(jsonPath("$", hasSize(3)));
    }

    @Test
    public void mergeAndDismissValidateTheirInput() throws Exception {
        mvc.perform(post("/api/duplicates/merge").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"keepId\":3,\"removeId\":3,\"contact\":{\"name\":\"X\"}}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/duplicates/merge").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"keepId\":3,\"removeId\":4,\"contact\":{\"name\":\"\"}}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("contact.name"));
        mvc.perform(post("/api/duplicates/dismiss").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstId\":1,\"secondId\":999999}"))
                .andExpect(status().isNotFound());
        mvc.perform(post("/api/duplicates/dismiss").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }
}
