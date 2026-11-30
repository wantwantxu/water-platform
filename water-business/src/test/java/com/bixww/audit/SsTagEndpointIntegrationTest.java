package com.bixww.audit;

import com.bixww.platform.WaterBusinessApplication;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = WaterBusinessApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("audit")
@WithMockUser(username = "audit-user")
class SsTagEndpointIntegrationTest {
    private static final String PREFIX = "AUDIT_";
    private static final String LIKE_PATTERN = "AUDIT!_%";
    private static final String BASE = "/ss/notify/tag";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private ObjectMapper mapper;

    @BeforeEach
    @AfterEach
    void cleanAuditRows() {
        jdbc.update("DELETE FROM SS_TAG WHERE NAME LIKE ? ESCAPE '!'", LIKE_PATTERN);
    }

    @Test
    void fullCrudFlowVerifiesEveryDatabaseState() throws Exception {
        String name = PREFIX + UUID.randomUUID();
        MvcResult saved = mvc.perform(post(BASE + "/save")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + name + "\",\"comments\":\"created\",\"systemFlag\":false}"))
                .andExpect(status().isOk()).andReturn();
        JsonNode saveBody = mapper.readTree(saved.getResponse().getContentAsString());
        assertThat(saveBody.path("code").asLong()).isEqualTo(200);
        assertThat(saveBody.path("result").asInt()).isEqualTo(1);
        Integer id = jdbc.queryForObject("SELECT ID FROM SS_TAG WHERE NAME = ?", Integer.class, name);
        assertThat(id).isPositive();
        assertThat(row(id)).containsEntry("NAME", name).containsEntry("SYSTEM_FLAG", false);

        MvcResult listed = mvc.perform(get(BASE + "/list"))
                .andExpect(status().isOk()).andReturn();
        JsonNode listBody = mapper.readTree(listed.getResponse().getContentAsString());
        assertThat(listBody.path("code").asLong()).isEqualTo(200);
        assertThat(listBody.path("result").toString()).contains(name);

        MvcResult updated = mvc.perform(post(BASE + "/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":" + id + ",\"name\":\"" + name + "\",\"comments\":\"updated\",\"systemFlag\":false}"))
                .andExpect(status().isOk()).andReturn();
        assertThat(mapper.readTree(updated.getResponse().getContentAsString()).path("result").asInt()).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT COMMENTS FROM SS_TAG WHERE ID = ?", String.class, id)).isEqualTo("updated");

        MvcResult deleted = mvc.perform(post(BASE + "/delete").param("id", id.toString()))
                .andExpect(status().isOk()).andReturn();
        assertThat(mapper.readTree(deleted.getResponse().getContentAsString()).path("result").asInt()).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM SS_TAG WHERE ID = ?", Integer.class, id)).isZero();
    }

    @Test
    void missingDeleteParameterIsRejectedWithoutDatabaseChange() throws Exception {
        MvcResult result = mvc.perform(post(BASE + "/delete")).andExpect(status().isOk()).andReturn();
        JsonNode body = mapper.readTree(result.getResponse().getContentAsString());
        assertThat(body.path("code").asLong()).isEqualTo(400);
        assertThat(body.path("message").asText()).contains("id");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM SS_TAG", Integer.class)).isZero();
    }

    @Test
    void invalidDeleteTypeReturnsBadRequest() throws Exception {
        MvcResult result = mvc.perform(post(BASE + "/delete").param("id", "not-a-number"))
                .andExpect(status().isOk()).andReturn();
        JsonNode body = mapper.readTree(result.getResponse().getContentAsString());
        assertThat(body.path("code").asLong()).isEqualTo(400);
        assertThat(body.path("message").asText()).contains("NumberFormatException");
    }

    @Test
    void deletingAbsentOrProtectedTagReturnsZero() throws Exception {
        MvcResult absent = mvc.perform(post(BASE + "/delete").param("id", "2147483647"))
                .andExpect(status().isOk()).andReturn();
        assertThat(mapper.readTree(absent.getResponse().getContentAsString()).path("result").asInt()).isZero();

        String name = PREFIX + UUID.randomUUID();
        jdbc.update("INSERT INTO SS_TAG(NAME, COMMENTS, SYSTEM_FLAG) VALUES (?, 'protected', TRUE)", name);
        Integer id = jdbc.queryForObject("SELECT ID FROM SS_TAG WHERE NAME = ?", Integer.class, name);
        MvcResult protectedResult = mvc.perform(post(BASE + "/delete").param("id", id.toString()))
                .andExpect(status().isOk()).andReturn();
        assertThat(mapper.readTree(protectedResult.getResponse().getContentAsString()).path("result").asInt()).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM SS_TAG WHERE ID = ?", Integer.class, id)).isEqualTo(1);
    }

    @Test
    void nullSystemFlagIsTreatedAsNonPresetAndCanBeDeleted() throws Exception {
        String name = PREFIX + UUID.randomUUID();
        jdbc.update("INSERT INTO SS_TAG(NAME, COMMENTS, SYSTEM_FLAG) VALUES (?, 'nullable', NULL)", name);
        Integer id = jdbc.queryForObject("SELECT ID FROM SS_TAG WHERE NAME = ?", Integer.class, name);
        assertThat(id).isNotNull();

        MvcResult deleted = mvc.perform(post(BASE + "/delete").param("id", id.toString()))
                .andExpect(status().isOk()).andReturn();
        JsonNode body = mapper.readTree(deleted.getResponse().getContentAsString());
        assertThat(body.path("result").asInt()).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM SS_TAG WHERE ID = ?", Integer.class, id)).isZero();
    }

    @Test
    void duplicateNameIsRejectedWithoutInsertingAnotherRow() throws Exception {
        String name = PREFIX + UUID.randomUUID();
        String body = "{\"name\":\"" + name + "\",\"comments\":\"duplicate\",\"systemFlag\":false}";
        MvcResult first = mvc.perform(post(BASE + "/save").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk()).andReturn();
        assertThat(mapper.readTree(first.getResponse().getContentAsString()).path("result").asInt()).isEqualTo(1);

        MvcResult second = mvc.perform(post(BASE + "/save").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk()).andReturn();
        assertThat(mapper.readTree(second.getResponse().getContentAsString()).path("result").asInt()).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM SS_TAG WHERE NAME = ?", Integer.class, name)).isEqualTo(1);
    }

    @Test
    void updatingAbsentTagReturnsZero() throws Exception {
        MvcResult result = mvc.perform(post(BASE + "/update").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":2147483647,\"name\":\"absent\",\"systemFlag\":false}"))
                .andExpect(status().isOk()).andReturn();
        assertThat(mapper.readTree(result.getResponse().getContentAsString()).path("result").asInt()).isZero();
    }

    @Test
    @WithAnonymousUser
    void anonymousAccessIsRejected() throws Exception {
        mvc.perform(get(BASE + "/list")).andExpect(status().isFailedDependency());
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM SS_TAG", Integer.class)).isZero();
    }

    private java.util.Map<String, Object> row(Integer id) {
        return jdbc.queryForMap("SELECT * FROM SS_TAG WHERE ID = ?", id);
    }
}
