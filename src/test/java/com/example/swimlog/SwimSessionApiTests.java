package com.example.swimlog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class SwimSessionApiTests {

    private final LocalDate today = LocalDate.now();

    @Autowired
    MockMvc mockMvc;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @BeforeEach
    void clean() {
        jdbcTemplate.update("delete from swim_session");
    }

    @Test
    void seedsDefaultSkills() throws Exception {
        mockMvc.perform(get("/api/skills"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(7))
                .andExpect(jsonPath("$[0].name").value("물 적응"));
    }

    @Test
    void createsAndListsSession() throws Exception {
        create(body(today, "  첫 수업  ", practice(1, "HARD")));

        mockMvc.perform(get("/api/sessions").param("from", today.toString()).param("to", today.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].memo").value("첫 수업"))
                .andExpect(jsonPath("$[0].practices[0].skillName").value("물 적응"))
                .andExpect(jsonPath("$[0].practices[0].rating").value("HARD"));
    }

    @Test
    void updatesKeptAddedAndRemovedPractices() throws Exception {
        String location = create(body(today, "", practice(1, "HARD"), practice(2, "HARD")));

        send(put(location), body(today, "", practice(2, "DONE"), practice(3, "PRACTICING")))
                .andExpect(status().isOk());

        mockMvc.perform(get(location))
                .andExpect(jsonPath("$.practices.length()").value(2))
                .andExpect(jsonPath("$.practices[0].skillId").value(2))
                .andExpect(jsonPath("$.practices[0].rating").value("DONE"))
                .andExpect(jsonPath("$.practices[1].skillId").value(3));
    }

    @Test
    void deletesSessionWithPractices() throws Exception {
        String location = create(body(today, "", practice(1, "HARD")));

        mockMvc.perform(delete(location)).andExpect(status().isNoContent());

        mockMvc.perform(get(location)).andExpect(status().isNotFound());
        assertThat(jdbcTemplate.queryForObject("select count(*) from practice", Integer.class)).isZero();
    }

    @Test
    void allowsSessionWithoutPractices() throws Exception {
        create(body(today, ""));
    }

    @Test
    void rejectsInvalidInput() throws Exception {
        expectBadRequest(body(today.plusDays(1), ""));
        expectBadRequest(body(today, "가".repeat(201)));
        expectBadRequest(body(today, "", practice(1, "HARD"), practice(1, "DONE")));
        expectBadRequest(body(today, "", practice(999, "HARD")));
        expectBadRequest(body(today, "", practice(1, "GREAT")));
        expectBadRequest("{\"type\":\"LESSON\",\"practices\":[]}");
    }

    @Test
    void returnsNotFoundForUnknownId() throws Exception {
        mockMvc.perform(get("/api/sessions/999")).andExpect(status().isNotFound());
        send(put("/api/sessions/999"), body(today, "")).andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/sessions/999")).andExpect(status().isNotFound());
    }

    private String create(String body) throws Exception {
        return send(post("/api/sessions"), body)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");
    }

    private void expectBadRequest(String body) throws Exception {
        send(post("/api/sessions"), body)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    private ResultActions send(
            org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder request, String body)
            throws Exception {
        return mockMvc.perform(request.contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private static String body(LocalDate date, String memo, String... practices) {
        return """
                {"swimDate":"%s","type":"LESSON","memo":"%s","practices":[%s]}
                """.formatted(date, memo, String.join(",", practices));
    }

    private static String practice(long skillId, String rating) {
        return "{\"skillId\":%d,\"rating\":\"%s\"}".formatted(skillId, rating);
    }
}
