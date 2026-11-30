package com.bixww.auth.basic;

import com.bixww.auth.basic.service.LoginTokenRedisService;
import com.bixww.auth.core.service.OauthUser;
import com.bixww.auth.core.util.SecurityUtils;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BasicTokenLifecycleTest {

    @Test
    void redisTokenLifetimeMustUseSeconds() {
        LoginTokenRedisService service = new LoginTokenRedisService();
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        ValueOperations<String, String> values = mock(ValueOperations.class);
        when(redis.opsForValue()).thenReturn(values);
        ReflectionTestUtils.setField(service, "stringRedisTemplate", redis);

        service.save("reader", "jti-1", 3600);
        service.refreshExpire("reader", 3600);

        verify(values).set("login:token:reader", "jti-1", 3600, TimeUnit.SECONDS);
        verify(redis).expire("login:token:reader", 3600, TimeUnit.SECONDS);
    }

    @Test
    void wrappingMustPreserveAbacIdentity() {
        OauthUser user = new OauthUser("7", Collections.singletonList("dept-1"), "reader", "password",
                "123", "ALL", true, true, true, true, AuthorityUtils.createAuthorityList("ROLE_2"));

        OauthUser wrapped = SecurityUtils.wrapUserDetails(user);

        assertThat(wrapped).isSameAs(user);
        assertThat(wrapped.getId()).isEqualTo("7");
        assertThat(wrapped.getDeptIds()).containsExactly("dept-1");
        assertThat(wrapped.getDataScope()).isEqualTo("ALL");
    }
}
