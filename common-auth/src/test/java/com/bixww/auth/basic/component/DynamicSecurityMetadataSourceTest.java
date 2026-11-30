package com.bixww.auth.basic.component;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DynamicSecurityMetadataSourceTest {

    @Test
    void shouldSkipStartupPreloadByDefault() {
        DynamicSecurityService service = mock(DynamicSecurityService.class);
        DynamicSecurityMetadataSource source = new DynamicSecurityMetadataSource();
        ReflectionTestUtils.setField(source, "dynamicSecurityService", service);
        ReflectionTestUtils.setField(source, "preloadSecurityMetadata", false);

        source.loadDataSource();

        verify(service, never()).loadDataSource();
    }

    @Test
    void shouldPreloadOnlyWhenEnabled() {
        DynamicSecurityService service = mock(DynamicSecurityService.class);
        when(service.loadDataSource()).thenReturn(Collections.emptyMap());
        DynamicSecurityMetadataSource source = new DynamicSecurityMetadataSource();
        ReflectionTestUtils.setField(source, "dynamicSecurityService", service);
        ReflectionTestUtils.setField(source, "preloadSecurityMetadata", true);

        source.loadDataSource();

        verify(service).loadDataSource();
    }
}
