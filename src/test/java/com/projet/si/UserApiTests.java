package com.projet.si;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class UserApiTests {

    @Autowired
    private MockMvc mvc;

    private int create(String json) throws Exception {
        String body = mvc.perform(post("/api/users").contentType(APPLICATION_JSON).content(json))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    @Test
    void createsAndReadsAUserWithNestedContracts() throws Exception {
        int id = create("""
                {"name": "Test", "professionalInformation":
                  {"professionalStatus": "employee", "contracts": [{"contractType": "CDI"}]}}""");

        mvc.perform(get("/api/users/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test"))
                .andExpect(jsonPath("$.professionalInformation.contracts[0].contractType").value("CDI"));
    }

    @Test
    void updateChangesEveryField() throws Exception {
        int id = create("{\"name\": \"Before\", \"nationality\": \"A\"}");

        mvc.perform(put("/api/users/" + id).contentType(APPLICATION_JSON)
                        .content("{\"name\": \"After\", \"nationality\": \"B\"}"))
                .andExpect(status().isOk());

        mvc.perform(get("/api/users/" + id))
                .andExpect(jsonPath("$.name").value("After"))
                .andExpect(jsonPath("$.nationality").value("B"));
    }

    @Test
    void deletesAUser() throws Exception {
        int id = create("{\"name\": \"Gone\"}");
        mvc.perform(delete("/api/users/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/users/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void unknownUserIsNotFound() throws Exception {
        mvc.perform(get("/api/users/99999")).andExpect(status().isNotFound());
        mvc.perform(put("/api/users/99999").contentType(APPLICATION_JSON).content("{}")).andExpect(status().isNotFound());
        mvc.perform(delete("/api/users/99999")).andExpect(status().isNotFound());
    }
}
