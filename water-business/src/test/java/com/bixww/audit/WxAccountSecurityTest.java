package com.bixww.audit;

import com.bixww.weixin.controller.WxAccountController;
import com.bixww.weixin.mapper.WxAccountMapper;
import com.bixww.weixin.model.WxAccount;
import com.bixww.weixin.service.WxAccountService;
import com.bixww.weixin.service.impl.WxAccountServiceImpl;
import me.chanjar.weixin.mp.api.WxMpService;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class WxAccountSecurityTest {
    @Test
    void controllerMasksCredentialsWithoutMutatingStoredEntity() {
        WxAccount account = account("real-secret", "real-token", "real-aes");
        WxAccountService service = mock(WxAccountService.class);
        when(service.list()).thenReturn(Collections.singletonList(account));
        when(service.getById("audit-appid")).thenReturn(account);
        WxAccountController controller = new WxAccountController();
        ReflectionTestUtils.setField(controller, "wxAccountService", service);

        List<WxAccount> listed = controller.list().getResult();
        WxAccount detail = controller.info("audit-appid").getResult();

        assertThat(listed.get(0).getSecret()).isEqualTo("******");
        assertThat(listed.get(0).getToken()).isEqualTo("******");
        assertThat(listed.get(0).getAesKey()).isEqualTo("******");
        assertThat(detail.getSecret()).isEqualTo("******");
        assertThat(account.getSecret()).isEqualTo("real-secret");
        assertThat(account.getToken()).isEqualTo("real-token");
        assertThat(account.getAesKey()).isEqualTo("real-aes");
    }

    @Test
    void updatingExistingAccountPreservesMaskedCredentials() {
        WxAccountMapper mapper = mock(WxAccountMapper.class);
        WxMpService wxMpService = mock(WxMpService.class);
        WxAccount existing = account("stored-secret", "stored-token", "stored-aes");
        when(mapper.selectById("audit-appid")).thenReturn(existing);
        when(mapper.updateById(any(WxAccount.class))).thenReturn(1);
        WxAccountServiceImpl service = new WxAccountServiceImpl();
        ReflectionTestUtils.setField(service, "wxAccountMapper", mapper);
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        ReflectionTestUtils.setField(service, "wxMpService", wxMpService);
        WxAccount request = account("******", "******", "******");

        assertThat(service.save(request)).isTrue();

        assertThat(request.getSecret()).isEqualTo("stored-secret");
        assertThat(request.getToken()).isEqualTo("stored-token");
        assertThat(request.getAesKey()).isEqualTo("stored-aes");
        verify(mapper).updateById(request);
        verify(mapper, never()).insert(any(WxAccount.class));
        verify(wxMpService).removeConfigStorage("audit-appid");
    }

    @Test
    void savingUnknownAccountInsertsInsteadOfAttemptingZeroRowUpdate() {
        WxAccountMapper mapper = mock(WxAccountMapper.class);
        WxMpService wxMpService = mock(WxMpService.class);
        when(mapper.selectById("audit-appid")).thenReturn(null);
        when(mapper.insert(any(WxAccount.class))).thenReturn(1);
        WxAccountServiceImpl service = new WxAccountServiceImpl();
        ReflectionTestUtils.setField(service, "wxAccountMapper", mapper);
        ReflectionTestUtils.setField(service, "baseMapper", mapper);
        ReflectionTestUtils.setField(service, "wxMpService", wxMpService);
        WxAccount request = account("new-secret", "new-token", "new-aes");

        assertThat(service.save(request)).isTrue();

        verify(mapper).insert(request);
        verify(mapper, never()).updateById(any(WxAccount.class));
    }

    private WxAccount account(String secret, String token, String aesKey) {
        WxAccount account = new WxAccount();
        account.setAppid("audit-appid");
        account.setName("audit");
        account.setSecret(secret);
        account.setToken(token);
        account.setAesKey(aesKey);
        return account;
    }
}
