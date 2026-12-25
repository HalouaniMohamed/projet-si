package com.projet.si;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.anonymous;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Tests the whole API, from the HTTP request to a real MySQL server in a container. */
@SpringBootTest(properties = "API_PASSWORD=test-only")
@AutoConfigureMockMvc
@Testcontainers
@WithMockUser
class UserApiTests {

    @Container
    @ServiceConnection
    static final MySQLContainer MYSQL = new MySQLContainer("mysql:8.4");

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate db;

    @BeforeEach
    void emptyDatabase() {
        db.update("DELETE FROM users");
        db.update("DELETE FROM contract");
        db.update("DELETE FROM professional_information");
        db.update("DELETE FROM contact");
        db.update("DELETE FROM bank_information");
    }

    private ResultActions send(String json) throws Exception {
        return mvc.perform(post("/api/users").contentType(APPLICATION_JSON).content(json));
    }

    private ResultActions replace(int id, String json) throws Exception {
        return mvc.perform(put("/api/users/" + id).contentType(APPLICATION_JSON).content(json));
    }

    private int create(String json) throws Exception {
        String body = send(json).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    private int rows(String table) {
        return db.queryForObject("SELECT COUNT(*) FROM " + table, Integer.class);
    }

    @Test
    void createsAndReadsARecord() throws Exception {
        int id = create("""
                {"name": "Test", "birthDate": "1990-05-17", "housing": {"monthlyRent": 650.10},
                 "professionalInformation": {"contracts": [{"contractType": "CDI", "startDate": "2024-01-02"}]}}""");

        mvc.perform(get("/api/users/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test"))
                .andExpect(jsonPath("$.birthDate").value("1990-05-17"))
                .andExpect(jsonPath("$.housing.monthlyRent").value(650.10))
                .andExpect(jsonPath("$.professionalInformation.contracts[0].contractType").value("CDI"))
                .andExpect(jsonPath("$.professionalInformation.contracts[0].startDate").value("2024-01-02"));
    }

    @Test
    void createReturnsTheAddressOfTheNewRecord() throws Exception {
        String location = send("{\"name\": \"Test\"}").andReturn().getResponse().getHeader("Location");
        mvc.perform(get(location)).andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Test"));
    }

    @Test
    void createNeverOverwritesAnExistingRecord() throws Exception {
        int id = create("{\"name\": \"Alice\"}");
        int other = create("{\"id\": " + id + ", \"name\": \"Mallory\"}");

        assertThat(other).isNotEqualTo(id);
        mvc.perform(get("/api/users/" + id)).andExpect(jsonPath("$.name").value("Alice"));
    }

    @Test
    void updateReplacesTheRecordAndLeavesNoOldRows() throws Exception {
        int id = create("""
                {"name": "Before", "nationality": "A", "contact": {"email": "old@example.com"},
                 "bankInformation": {"iban": "OLD"},
                 "professionalInformation": {"contracts": [{"contractType": "CDD"}, {"contractType": "Stage"}]}}""");

        replace(id, """
                {"name": "After", "contact": {"email": "new@example.com"},
                 "professionalInformation": {"contracts": [{"contractType": "CDI"}]}}""")
                .andExpect(status().isOk());

        mvc.perform(get("/api/users/" + id))
                .andExpect(jsonPath("$.name").value("After"))
                .andExpect(jsonPath("$.nationality").isEmpty())
                .andExpect(jsonPath("$.contact.email").value("new@example.com"))
                .andExpect(jsonPath("$.bankInformation").isEmpty())
                .andExpect(jsonPath("$.professionalInformation.contracts.length()").value(1))
                .andExpect(jsonPath("$.professionalInformation.contracts[0].contractType").value("CDI"));
        assertThat(rows("contact")).isEqualTo(1);
        assertThat(rows("bank_information")).isZero();
        assertThat(rows("contract")).isEqualTo(1);
    }

    @Test
    void deleteRemovesAllThePersonalData() throws Exception {
        int id = create("""
                {"name": "Gone", "contact": {"email": "gone@example.com"}, "bankInformation": {"iban": "X"},
                 "professionalInformation": {"contracts": [{"contractType": "CDI"}]}}""");

        mvc.perform(delete("/api/users/" + id)).andExpect(status().isNoContent());

        mvc.perform(get("/api/users/" + id)).andExpect(status().isNotFound());
        assertThat(rows("contact") + rows("bank_information") + rows("professional_information") + rows("contract"))
                .isZero();
    }

    @Test
    void listIsPagedAndHidesPrivateData() throws Exception {
        create("{\"name\": \"One\", \"bankInformation\": {\"iban\": \"SECRET\"}}");
        create("{\"name\": \"Two\"}");
        create("{\"name\": \"Three\"}");

        mvc.perform(get("/api/users?page=0&size=2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].name").value("One"))
                .andExpect(jsonPath("$.content[0].bankInformation").doesNotExist())
                .andExpect(jsonPath("$.page.totalElements").value(3));
        mvc.perform(get("/api/users?size=1000")).andExpect(status().isBadRequest());
    }

    @Test
    void unknownUserIsNotFound() throws Exception {
        mvc.perform(get("/api/users/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("User 99999 not found"));
        replace(99999, "{\"name\": \"Test\"}").andExpect(status().isNotFound());
        mvc.perform(delete("/api/users/99999")).andExpect(status().isNotFound());
    }

    @Test
    void wrongFieldsAreNamedInTheAnswer() throws Exception {
        send("""
                {"name": " ", "contact": {"email": "not-an-email"}, "housing": {"monthlyRent": -5},
                 "disability": {"disabilityRate": 101}}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors['contact.email']").exists())
                .andExpect(jsonPath("$.errors['housing.monthlyRent']").exists())
                .andExpect(jsonPath("$.errors['disability.disabilityRate']").exists());
        assertThat(rows("users")).isZero();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"name\": \"Test\", \"birthDate\": \"banana\"}",
            "{\"name\": \"Test\", \"birthDate\": \"2999-01-01\"}",
            "{\"name\": \"Test\", \"professionalInformation\": {\"monthlyIncome\": 1.234}}",
            "{\"name\": \"Test\", \"professionalInformation\": {\"contracts\": [null]}}",
            "not json"})
    void badValuesAreRefused(String json) throws Exception {
        send(json).andExpect(status().isBadRequest());
    }

    @Test
    void tooLongTextIsRefusedWithoutDatabaseDetails() throws Exception {
        send("{\"name\": \"" + "a".repeat(300) + "\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("A value is too long or not allowed."));
    }

    @Test
    void theApiNeedsALogin() throws Exception {
        mvc.perform(get("/api/users").with(anonymous())).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/users").with(httpBasic("admin", "wrong"))).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/users").with(httpBasic("admin", "test-only"))).andExpect(status().isOk());
    }

    @Test
    void theHealthCheckIsOpenAndShowsNoDetails() throws Exception {
        mvc.perform(get("/actuator/health").with(anonymous()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.components").doesNotExist());
    }
}
