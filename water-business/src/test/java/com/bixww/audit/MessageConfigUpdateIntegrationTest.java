package com.bixww.audit;

import com.bixww.platform.WaterBusinessApplication;
import com.bixww.auth.core.context.DataScopeContext;
import com.bixww.ss.dto.SsMessageConfigDto;
import com.bixww.ss.query.SsQuery;
import com.bixww.ss.service.SsMessageConfigService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.context.request.RequestContextHolder;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = WaterBusinessApplication.class, properties = {
        "platform.auth.abac.enabled=true",
        "logging.level.com.bixww.business.abac=DEBUG"
})
@ActiveProfiles("audit")
class MessageConfigUpdateIntegrationTest {
    private static final String STCD = "AUDIT_MESSAGE_CONFIG";

    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private SsMessageConfigService service;

    @BeforeEach
    @AfterEach
    void cleanAuditRows() {
        DataScopeContext.clear();
        RequestContextHolder.resetRequestAttributes();
        jdbc.update("DELETE FROM SS_MESSAGE_CONFIG WHERE STCD = ?", STCD);
    }

    @Test
    void updatingRowDoesNotConflictWithItself() {
        DataScopeContext.setAllowedStcds(Collections.singleton(STCD));
        jdbc.update("INSERT INTO SS_MESSAGE_CONFIG(MSG_TYPE, STCD, SEND_TYPE, RECEIPT_PERSON, CONTACT_WAY) "
                + "VALUES ('rain', ?, 'sms', 'audit', 'before')", STCD);
        Integer id = jdbc.queryForObject("SELECT ID FROM SS_MESSAGE_CONFIG WHERE STCD = ?", Integer.class, STCD);
        SsMessageConfigDto update = new SsMessageConfigDto();
        update.setId(id);
        update.setMsgType("rain");
        update.setStcd(STCD);
        update.setSendType("sms");
        update.setReceiptPerson("audit");
        update.setContactWay("after");

        assertThat(service.update(update)).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT CONTACT_WAY FROM SS_MESSAGE_CONFIG WHERE ID = ?", String.class, id))
                .isEqualTo("after");
    }

    @Test
    void limitedUserCannotReadOrMutateAnotherStationConfiguration() {
        jdbc.update("INSERT INTO SS_MESSAGE_CONFIG(MSG_TYPE, STCD, SEND_TYPE, RECEIPT_PERSON, CONTACT_WAY) "
                + "VALUES ('rain', ?, 'sms', 'foreign', 'before')", STCD);
        Integer id = jdbc.queryForObject("SELECT ID FROM SS_MESSAGE_CONFIG WHERE STCD = ?", Integer.class, STCD);
        DataScopeContext.setAllowedStcds(Collections.singleton("AUDIT_OTHER_STATION"));
        try {
            SsQuery delete = new SsQuery();
            delete.setId(id.toString());
            assertThat(service.deleteByID(delete)).isZero();
            SsMessageConfigDto update = new SsMessageConfigDto();
            update.setId(id);
            update.setStcd(STCD);
            update.setContactWay("after");
            assertThat(service.update(update)).isZero();
            assertThat(service.selectNameList(update)).isEmpty();
            assertThat(jdbc.queryForObject("SELECT CONTACT_WAY FROM SS_MESSAGE_CONFIG WHERE ID = ?", String.class, id))
                    .isEqualTo("before");
        } finally {
            DataScopeContext.clear();
        }
    }

    @Test
    void updatingRowStillRejectsAnotherDuplicate() {
        DataScopeContext.setAllowedStcds(Collections.singleton(STCD));
        jdbc.update("INSERT INTO SS_MESSAGE_CONFIG(MSG_TYPE, STCD, SEND_TYPE, RECEIPT_PERSON, CONTACT_WAY) "
                + "VALUES ('rain', ?, 'sms', 'audit', 'first')", STCD);
        jdbc.update("INSERT INTO SS_MESSAGE_CONFIG(MSG_TYPE, STCD, SEND_TYPE, RECEIPT_PERSON, CONTACT_WAY) "
                + "VALUES ('rain', ?, 'sms', 'audit', 'second')", STCD);
        Integer id = jdbc.queryForObject("SELECT MIN(ID) FROM SS_MESSAGE_CONFIG WHERE STCD = ?", Integer.class, STCD);
        SsMessageConfigDto update = new SsMessageConfigDto();
        update.setId(id);
        update.setMsgType("rain");
        update.setStcd(STCD);
        update.setSendType("sms");
        update.setReceiptPerson("audit");
        update.setContactWay("after");

        assertThat(service.update(update)).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM SS_MESSAGE_CONFIG WHERE CONTACT_WAY = 'after'", Integer.class))
                .isZero();
    }
}
