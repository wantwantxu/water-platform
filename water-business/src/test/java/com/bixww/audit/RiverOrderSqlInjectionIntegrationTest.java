package com.bixww.audit;

import com.bixww.auth.abac.engine.PolicyEvaluator;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = com.bixww.platform.WaterBusinessApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("audit")
@WithMockUser(username = "audit-user")
class RiverOrderSqlInjectionIntegrationTest {
    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private ObjectMapper mapper;
    @MockBean
    private PolicyEvaluator policyEvaluator;

    @BeforeEach
    void seed() {
        when(policyEvaluator.evaluate(anyList())).thenReturn(null);
        jdbc.update("DELETE FROM ST_RIVER_R");
        jdbc.update("DELETE FROM ST_STBPRP_B");
        jdbc.update("INSERT INTO ST_STBPRP_B(STCD, STNM, STTP, LGTD, LTTD) VALUES ('AUDIT_RIVER_A', 'Audit River A', 'SS', 120, 30)");
        jdbc.update("INSERT INTO ST_STBPRP_B(STCD, STNM, STTP, LGTD, LTTD) VALUES ('AUDIT_RIVER_B', 'Audit River B', 'SS', 121, 31)");
        jdbc.update("INSERT INTO ST_RIVER_R(STCD, TM, Z, Q) VALUES ('AUDIT_RIVER_A', '2026-01-01 00:00:00', 10, 5)");
        jdbc.update("INSERT INTO ST_RIVER_R(STCD, TM, Z, Q) VALUES ('AUDIT_RIVER_B', '2026-01-01 01:00:00', 5, 20)");
    }

    @AfterEach
    void clean() {
        jdbc.update("DELETE FROM ST_RIVER_R");
        jdbc.update("DELETE FROM ST_STBPRP_B");
    }

    @Test
    void arbitrarySqlExpressionInOrderByIsIgnored() throws Exception {
        String expression = "CASE WHEN (SELECT COUNT(*) FROM ST_STBPRP_B) > 0 THEN z ELSE q END";
        MvcResult result = mvc.perform(get("/sl/stRiverR/listLatestWaterByStation")
                        .param("startDate", "2026-01-01T00:00:00")
                        .param("endDate", "2026-01-02T00:00:00")
                        .param("orderBy", expression)
                        .param("orderType", "ASC"))
                .andExpect(status().isOk()).andReturn();
        JsonNode body = mapper.readTree(result.getResponse().getContentAsString());
        assertThat(body.path("code").asLong()).isEqualTo(200);
        assertThat(body.path("result")).hasSize(2);
        assertThat(body.path("result").get(0).path("stcd").asText()).isEqualTo("AUDIT_RIVER_B");
        assertThat(body.path("result").get(1).path("stcd").asText()).isEqualTo("AUDIT_RIVER_A");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM ST_STBPRP_B", Integer.class)).isEqualTo(2);
    }

    @Test
    void arbitrarySqlFragmentInOrderTypeIsIgnored() throws Exception {
        MvcResult result = mvc.perform(get("/sl/stRiverR/listLatestWaterByStation")
                        .param("startDate", "2026-01-01T00:00:00")
                        .param("endDate", "2026-01-02T00:00:00")
                        .param("orderBy", "z")
                        .param("orderType", "DESC NULLS LAST"))
                .andExpect(status().isOk()).andReturn();
        JsonNode body = mapper.readTree(result.getResponse().getContentAsString());
        assertThat(body.path("code").asLong()).isEqualTo(200);
        assertThat(body.path("result")).hasSize(2);
        assertThat(body.path("result").get(0).path("stcd").asText()).isEqualTo("AUDIT_RIVER_B");
        assertThat(body.path("result").get(1).path("stcd").asText()).isEqualTo("AUDIT_RIVER_A");
    }
}
