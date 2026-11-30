package com.bixww.audit;

import com.bixww.sl.dao.StRsvrRDao;
import com.bixww.sl.query.RsvrQueryParam;
import com.bixww.sl.service.impl.StRsvrRServiceImpl;
import com.bixww.auth.core.context.DataScopeContext;
import com.bixww.xcommon.cache.HotCacheService;
import com.fasterxml.jackson.core.type.TypeReference;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RsvrCacheKeyCollisionTest {
    @Test
    void stationSortDirectionAndDataScopeArePartOfCacheKey() {
        StRsvrRDao dao = mock(StRsvrRDao.class);
        HotCacheService cache = mock(HotCacheService.class);
        when(cache.getOrLoad(eq("rsvr_latest"), any(), any(TypeReference.class), any(Supplier.class)))
                .thenAnswer(invocation -> ((Supplier<?>) invocation.getArgument(3)).get());
        when(dao.getLatestByStation(any())).thenReturn(Collections.emptyList());
        StRsvrRServiceImpl service = new StRsvrRServiceImpl();
        ReflectionTestUtils.setField(service, "stRsvrRDao", dao);
        ReflectionTestUtils.setField(service, "hotCacheService", cache);

        try {
            DataScopeContext.setAllowedStcds(Collections.singleton("AUDIT_RSVR_A"));
            service.getLatestByStation(base("AUDIT_RSVR_A", "ASC"));
            service.getLatestByStation(base("AUDIT_RSVR_B", "ASC"));
            service.getLatestByStation(base("AUDIT_RSVR_A", "DESC"));
            DataScopeContext.setAllowedStcds(Collections.singleton("AUDIT_RSVR_B"));
            service.getLatestByStation(base("AUDIT_RSVR_A", "ASC"));
        } finally {
            DataScopeContext.clear();
        }

        ArgumentCaptor<String> keys = ArgumentCaptor.forClass(String.class);
        verify(cache, times(4)).getOrLoad(eq("rsvr_latest"), keys.capture(), any(TypeReference.class), any(Supplier.class));
        assertThat(keys.getAllValues().get(0)).isNotEqualTo(keys.getAllValues().get(1));
        assertThat(keys.getAllValues().get(0)).isNotEqualTo(keys.getAllValues().get(2));
        assertThat(keys.getAllValues().get(0)).isNotEqualTo(keys.getAllValues().get(3));
    }

    private RsvrQueryParam base(String stcd, String direction) {
        RsvrQueryParam param = new RsvrQueryParam();
        param.setStcd(stcd);
        param.setStartDate(LocalDateTime.of(2026, 1, 1, 0, 0));
        param.setEndDate(LocalDateTime.of(2026, 1, 2, 0, 0));
        param.setOrderBy("tm");
        param.setOrderType(direction);
        return param;
    }
}
