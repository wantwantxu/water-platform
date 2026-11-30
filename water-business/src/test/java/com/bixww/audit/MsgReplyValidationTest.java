package com.bixww.audit;

import com.bixww.weixin.model.MsgReplyRule;
import com.bixww.weixin.service.MsgReplyRuleService;
import com.bixww.weixin.service.MsgReplyService;
import com.bixww.weixin.service.impl.MsgReplyServiceImpl;
import me.chanjar.weixin.mp.api.WxMpService;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doCallRealMethod;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class MsgReplyValidationTest {
    @Test
    void unknownReplyTypeFailsInsteadOfReportingSuccess() throws Exception {
        MsgReplyService service = mock(MsgReplyService.class);
        doCallRealMethod().when(service).replyOrThrow("openid", "unsupported", "content");

        assertThatThrownBy(() -> service.replyOrThrow("openid", "unsupported", "content"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("不支持的回复类型");
    }

    @Test
    void autoReplyRejectsInvalidRuleBeforeScheduling() {
        MsgReplyRuleService rules = mock(MsgReplyRuleService.class);
        WxMpService wxService = mock(WxMpService.class);
        MsgReplyRule rule = new MsgReplyRule();
        rule.setReplyType("unsupported");
        when(rules.getMatchedRules(anyString(), anyBoolean(), anyString()))
                .thenReturn(Collections.singletonList(rule));
        MsgReplyServiceImpl service = new MsgReplyServiceImpl();
        ReflectionTestUtils.setField(service, "msgReplyRuleService", rules);
        ReflectionTestUtils.setField(service, "wxMpService", wxService);

        assertThat(service.tryAutoReply("appid", false, "openid", "keyword")).isFalse();
        verifyNoInteractions(wxService);
    }
}
