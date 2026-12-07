package contacts.api;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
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

/** Drives the real Spring MVC stack against the migrated, seeded H2 database. */
@RunWith(SpringRunner.class)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class ContactApiTest {

    @Autowired
    private MockMvc mvc;

    private static final String VALID = "{\"name\":\" Ada Lovelace \",\"organization\":\"Analytical Engines\","
            + "\"phone\":\"555-010-0199\",\"email\":\"ada@example.test\",\"tags\":[\"Math\",\"history\"]}";

    @Test
    public void listsDemoContactsSortedByName() throws Exception {
        mvc.perform(get("/api/contacts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(12)))
                .andExpect(jsonPath("$[0].name").value("Bob Alvarez"));
    }

    @Test
    public void searchMatchesNamesOrganizationsAndTags() throws Exception {
        mvc.perform(get("/api/contacts").param("q", "northwind")).andExpect(jsonPath("$", hasSize(3)));
        mvc.perform(get("/api/contacts").param("q", "robotics")).andExpect(jsonPath("$", hasSize(2)));
        mvc.perform(get("/api/contacts").param("q", "100%")).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    public void createReadUpdateDelete() throws Exception {
        String location = mvc.perform(post("/api/contacts").contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/contacts/")))
                .andExpect(jsonPath("$.name").value("Ada Lovelace"))
                .andExpect(jsonPath("$.tags[0]").value("history"))
                .andExpect(jsonPath("$.tags[1]").value("math"))
                .andReturn().getResponse().getHeader("Location");

        mvc.perform(put(location).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Ada King\",\"notes\":\"Countess of Lovelace\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ada King"))
                .andExpect(jsonPath("$.tags", hasSize(0)));

        mvc.perform(delete(location)).andExpect(status().isNoContent());
        mvc.perform(get(location)).andExpect(status().isNotFound()).andExpect(jsonPath("$.error").value("not_found"));
    }

    @Test
    public void validationErrorsListEveryBadField() throws Exception {
        mvc.perform(post("/api/contacts").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"  \",\"email\":\"not-an-email\",\"phone\":\"call me\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("validation_failed"))
                .andExpect(jsonPath("$.fieldErrors", hasSize(3)))
                .andExpect(jsonPath("$.fieldErrors[0].field").value("email"))
                .andExpect(jsonPath("$.fieldErrors[1].field").value("name"))
                .andExpect(jsonPath("$.fieldErrors[2].field").value("phone"));
    }

    @Test
    public void invalidTagsUseTheSameErrorShape() throws Exception {
        mvc.perform(post("/api/contacts").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Tag Tester\",\"tags\":[\"<b>\"]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("tags"));
    }

    @Test
    public void malformedRequestsGetConsistentErrors() throws Exception {
        mvc.perform(post("/api/contacts").contentType(MediaType.APPLICATION_JSON).content("{\"name\":"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("malformed_request"));
        mvc.perform(get("/api/contacts/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("malformed_request"));
        mvc.perform(post("/api/contacts").contentType(MediaType.TEXT_PLAIN).content("hello"))
                .andExpect(status().isUnsupportedMediaType());
        mvc.perform(put("/api/contacts/999999").contentType(MediaType.APPLICATION_JSON).content(VALID))
                .andExpect(status().isNotFound());
    }
}
