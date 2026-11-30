package com.bixww.audit;

import com.bixww.platform.WaterBusinessApplication;
import com.bixww.weixin.dao.WxUserStationsDao;
import com.bixww.weixin.dto.WxUserStationsDto;
import com.bixww.weixin.query.WxUserStationsQuery;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = WaterBusinessApplication.class, properties = "platform.auth.abac.enabled=true")
@ActiveProfiles("audit")
class WxUserStationsQueryTest {

    private static final String STATION_A = "AUDIT_WX_STATION_A";
    private static final String STATION_B = "AUDIT_WX_STATION_B";

    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private WxUserStationsDao dao;

    @BeforeEach
    @AfterEach
    void cleanAuditRows() {
        jdbc.update("DELETE FROM SS_USERS_STATIONS WHERE STCD IN (?, ?)", STATION_A, STATION_B);
        jdbc.update("DELETE FROM ST_STBPRP_B WHERE STCD IN (?, ?)", STATION_A, STATION_B);
    }

    @Test
    void diffStationsExcludeOnlyTheCurrentUsersSubscriptions() {
        jdbc.update("INSERT INTO ST_STBPRP_B (STCD, STNM, STTP) VALUES (?, 'Station A', 'RR')", STATION_A);
        jdbc.update("INSERT INTO ST_STBPRP_B (STCD, STNM, STTP) VALUES (?, 'Station B', 'RR')", STATION_B);
        jdbc.update("INSERT INTO SS_USERS_STATIONS (USER_ID, STCD, STATUS) VALUES ('user-a', ?, '1')", STATION_A);
        jdbc.update("INSERT INTO SS_USERS_STATIONS (USER_ID, STCD, STATUS) VALUES ('user-b', ?, '1')", STATION_B);

        assertThat(stationCodes("user-a")).containsExactly(STATION_B);
        assertThat(stationCodes("user-b")).containsExactly(STATION_A);
    }

    private List<String> stationCodes(String userId) {
        WxUserStationsQuery query = new WxUserStationsQuery();
        query.setUserId(userId);
        return dao.listDiffStation(query).stream().map(WxUserStationsDto::getStcd).collect(Collectors.toList());
    }
}
