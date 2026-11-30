package com.bixww.business.integration;

import com.bixww.auth.basic.service.LoginTokenRedisService;
import com.bixww.platform.WaterBusinessApplication;
import com.bixww.auth.abac.engine.PolicyEvaluator;
import com.bixww.auth.core.service.OauthUser;
import com.bixww.video.org.mapper.SsVideoOrgMapper;
import com.bixww.video.platform.mapper.SsVideoPlatformMapper;
import com.bixww.video.platform.model.SsVideoPlatform;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = WaterBusinessApplication.class, properties = {
        "platform.auth.mode=basic",
        "platform.auth.abac.enabled=true",
        "jwt.secret=audit-integration-test-secret-key-0123456789",
        "jwt.expiration=3600",
        "jwt.tokenHead=Bearer",
        "jwt.tokenHeader=Authorization",
        "logging.level.com.bixww.business.abac=DEBUG"
})
@AutoConfigureMockMvc
@ActiveProfiles("audit")
class BasicRbacAbacIntegrationTest {

    private static final String STATION_A = "AUDIT_AUTH_A";
    private static final String STATION_B = "AUDIT_AUTH_B";
    private static final String STATION_C = "AUDIT_AUTH_C";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private ObjectMapper mapper;
    @Autowired
    private JdbcTemplate jdbc;

    @MockBean
    private UserDetailsService userDetailsService;
    @MockBean
    private LoginTokenRedisService tokenService;
    @MockBean
    private PolicyEvaluator policyEvaluator;
    @MockBean
    private SsVideoPlatformMapper videoPlatformMapper;
    @MockBean
    private SsVideoOrgMapper videoOrgMapper;

    private final Map<String, String> activeTokens = new ConcurrentHashMap<>();

    @BeforeEach
    void setUp() {
        jdbc.update("DELETE FROM st_stbprp_b WHERE stcd IN (?, ?, ?)", STATION_A, STATION_B, STATION_C);
        jdbc.update("INSERT INTO st_stbprp_b (stcd, stnm, sttp) VALUES (?, 'Station A', 'RR')", STATION_A);
        jdbc.update("INSERT INTO st_stbprp_b (stcd, stnm, sttp) VALUES (?, 'Station B', 'RR')", STATION_B);
        jdbc.update("INSERT INTO st_stbprp_b (stcd, stnm, sttp) VALUES (?, 'Station C', 'RR')", STATION_C);

        String password = PasswordEncoderFactories.createDelegatingPasswordEncoder().encode("password");
        when(userDetailsService.loadUserByUsername("operator-a")).thenReturn(user("operator-a", "OPERATOR_A", password,
                "ROLE_OPERATOR_A", "auth:test", "video:platform:list", "video:org:tree"));
        when(userDetailsService.loadUserByUsername("operator-b")).thenReturn(user("operator-b", "OPERATOR_B", password,
                "ROLE_OPERATOR_B"));

        SsVideoPlatform platform = new SsVideoPlatform();
        platform.setId("AUDIT_VIDEO_PLATFORM");
        platform.setName("Audit platform");
        platform.setAppSecret("audit-secret");
        when(videoPlatformMapper.selectList(any())).thenReturn(Collections.singletonList(platform));
        when(videoOrgMapper.selectList(any())).thenReturn(Collections.emptyList());

        activeTokens.clear();
        doAnswer(invocation -> {
            activeTokens.put(invocation.getArgument(0), invocation.getArgument(1));
            return null;
        }).when(tokenService).save(anyString(), anyString(), anyLong());
        when(tokenService.isValid(anyString(), anyString())).thenAnswer(invocation ->
                activeTokens.containsKey(invocation.getArgument(0))
                        && activeTokens.get(invocation.getArgument(0)).equals(invocation.getArgument(1)));
        doAnswer(invocation -> {
            activeTokens.remove(invocation.getArgument(0));
            return null;
        }).when(tokenService).remove(anyString());

        when(policyEvaluator.evaluate(anyList())).thenAnswer(invocation -> {
            List<String> roles = invocation.getArgument(0);
            if (roles.contains("OPERATOR_A")) {
                return new HashSet<>(Arrays.asList(STATION_A, STATION_C));
            }
            if (roles.contains("OPERATOR_B")) {
                return Collections.singleton(STATION_B);
            }
            return Collections.emptySet();
        });
    }

    @AfterEach
    void cleanUp() {
        jdbc.update("DELETE FROM st_stbprp_b WHERE stcd IN (?, ?, ?)", STATION_A, STATION_B, STATION_C);
    }

    @Test
    void differentAccountsEnforceRbacAndSingleSessionLifecycle() throws Exception {
        mvc.perform(get("/auth/test/echo")).andExpect(status().isUnauthorized());

        String tokenA = login("operator-a");
        String tokenB = login("operator-b");

        mvc.perform(get("/auth/test/echo").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk());
        mvc.perform(get("/auth/test/perm").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk());
        mvc.perform(get("/auth/test/perm").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());

        String secondTokenA = login("operator-a");
        mvc.perform(get("/auth/test/echo").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/auth/test/echo").header("Authorization", "Bearer " + secondTokenA))
                .andExpect(status().isOk());

        mvc.perform(post("/auth/logout").header("Authorization", "Bearer " + secondTokenA))
                .andExpect(status().isOk());
        mvc.perform(get("/auth/test/echo").header("Authorization", "Bearer " + secondTokenA))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/auth/test/echo").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isOk());
    }

    @Test
    void videoEndpointsEnforceButtonPermissions() throws Exception {
        mvc.perform(get("/video/platform/list")).andExpect(status().isUnauthorized());

        String tokenA = login("operator-a");
        String tokenB = login("operator-b");

        mvc.perform(get("/video/platform/list").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result[0].appSecret").value("******"));
        mvc.perform(get("/video/org/tree").header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").isArray());

        mvc.perform(get("/video/platform/list").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());
        mvc.perform(get("/video/org/tree").header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());
    }

    @Test
    void differentAccountsSeeOnlyAbacStationsAndCannotCrossUpdateOrDelete() throws Exception {
        String tokenA = login("operator-a");
        String tokenB = login("operator-b");

        Set<String> stationsA = stationCodes("/sl/stStbprpB/listAll", tokenA);
        Set<String> stationsB = stationCodes("/sl/stStbprpB/listAll", tokenB);
        assertThat(stationsA).containsExactlyInAnyOrder(STATION_A, STATION_C);
        assertThat(stationsB).containsExactly(STATION_B);

        JsonNode ownDetail = response(get("/sl/stStbprpB/get").param("stcd", STATION_B)
                .header("Authorization", "Bearer " + tokenB));
        assertThat(ownDetail.path("result").path("stcd").asText()).isEqualTo(STATION_B);
        JsonNode foreignDetail = response(get("/sl/stStbprpB/get").param("stcd", STATION_A)
                .header("Authorization", "Bearer " + tokenB));
        assertThat(foreignDetail.path("result").isNull()).isTrue();

        JsonNode blockedUpdate = response(put("/sl/stStbprpB")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"stcd\":\"" + STATION_A + "\",\"stnm\":\"unauthorized\"}")
                .header("Authorization", "Bearer " + tokenB));
        assertThat(blockedUpdate.path("result").asInt()).isZero();
        assertThat(jdbc.queryForObject("SELECT stnm FROM st_stbprp_b WHERE stcd = ?", String.class, STATION_A))
                .isEqualTo("Station A");

        JsonNode blockedDelete = response(delete("/sl/stStbprpB/" + STATION_A)
                .header("Authorization", "Bearer " + tokenB));
        assertThat(blockedDelete.path("result").asInt()).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM st_stbprp_b WHERE stcd = ?", Integer.class, STATION_A))
                .isEqualTo(1);

        JsonNode allowedDelete = response(delete("/sl/stStbprpB/" + STATION_B)
                .header("Authorization", "Bearer " + tokenB));
        assertThat(allowedDelete.path("result").asInt()).isEqualTo(1);
    }

    private String login(String username) throws Exception {
        JsonNode body = response(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + username + "\",\"password\":\"password\"}"));
        assertThat(body.path("code").asInt()).isEqualTo(200);
        assertThat(body.path("result").path("tokenType").asText()).isEqualTo("Bearer");
        return body.path("result").path("token").asText();
    }

    private Set<String> stationCodes(String path, String token) throws Exception {
        JsonNode result = response(get(path).header("Authorization", "Bearer " + token)).path("result");
        Set<String> codes = new HashSet<>();
        result.forEach(station -> codes.add(station.path("stcd").asText()));
        return codes;
    }

    private JsonNode response(org.springframework.test.web.servlet.RequestBuilder request) throws Exception {
        MvcResult result = mvc.perform(request).andExpect(status().isOk()).andReturn();
        return mapper.readTree(result.getResponse().getContentAsString());
    }

    private OauthUser user(String username, String roleId, String password, String... authorities) {
        return new OauthUser(username, Collections.singletonList("dept-" + roleId), username, password,
                null, "CUSTOM", true, true, true, true, AuthorityUtils.createAuthorityList(authorities));
    }
}
