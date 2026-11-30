package com.bixww.audit;

import com.bixww.sl.dao.StRiverRDao;
import com.bixww.sl.query.RiverQueryParam;
import com.bixww.sl.service.impl.StRiverRServiceImpl;
import com.bixww.auth.core.context.DataScopeContext;
import com.bixww.xcommon.cache.HotCacheService;
import com.fasterxml.jackson.core.type.TypeReference;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RiverCacheKeyCollisionTest {
    @Test
    void stationTypeAndDataScopeArePartOfCacheKey() {
        StRiverRDao dao = mock(StRiverRDao.class);
        HotCacheService cache = mock(HotCacheService.class);
        when(cache.getOrLoad(eq("river_latest"), any(), any(TypeReference.class), any(Supplier.class)))
                .thenAnswer(invocation -> ((Supplier<?>) invocation.getArgument(3)).get());
        when(dao.listLatestWaterByStation(any())).thenReturn(Collections.emptyList());
        StRiverRServiceImpl service = new StRiverRServiceImpl(dao, cache);

        try {
            DataScopeContext.setAllowedStcds(Collections.singleton("AUDIT_RIVER_A"));
            RiverQueryParam reservoir = base();
            reservoir.setSttpList(Collections.singletonList("RS"));
            service.listLatestWaterByStation(reservoir);

            RiverQueryParam rainfall = base();
            rainfall.setSttpList(Collections.singletonList("PP"));
            service.listLatestWaterByStation(rainfall);

            DataScopeContext.setAllowedStcds(Collections.singleton("AUDIT_RIVER_B"));
            service.listLatestWaterByStation(rainfall);
        } finally {
            DataScopeContext.clear();
        }

        ArgumentCaptor<String> keys = ArgumentCaptor.forClass(String.class);
        verify(cache, org.mockito.Mockito.times(3)).getOrLoad(eq("river_latest"), keys.capture(), any(TypeReference.class), any(Supplier.class));
        assertThat(keys.getAllValues().get(0)).isNotEqualTo(keys.getAllValues().get(1));
        assertThat(keys.getAllValues().get(1)).isNotEqualTo(keys.getAllValues().get(2));
    }

    private RiverQueryParam base() {
        RiverQueryParam param = new RiverQueryParam();
        param.setStcdList(Collections.singletonList("AUDIT_RIVER"));
        param.setStartDate(LocalDateTime.of(2026, 1, 1, 0, 0));
        param.setEndDate(LocalDateTime.of(2026, 1, 2, 0, 0));
        return param;
    }
}
