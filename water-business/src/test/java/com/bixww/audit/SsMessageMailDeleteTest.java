package com.bixww.audit;

import com.bixww.ss.mapper.SsMessageMailMapper;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SsMessageMailDeleteTest {

    private final SsMessageMailMapper mapper = mock(SsMessageMailMapper.class, CALLS_REAL_METHODS);

    @Test
    void nullIdsDoNotReportDeletedRows() {
        assertThat(mapper.deleteMultiple(null)).isZero();
        verify(mapper, never()).deleteBatchIds(anyList());
    }

    @Test
    void emptyIdsDoNotReportDeletedRows() {
        assertThat(mapper.deleteMultiple(new ArrayList<>())).isZero();
        verify(mapper, never()).deleteBatchIds(anyList());
    }

    @Test
    void nonEmptyIdsUseBatchDeleteResult() {
        ArrayList<String> ids = new ArrayList<>();
        ids.add("mail-id");
        when(mapper.deleteBatchIds(ids)).thenReturn(1);

        assertThat(mapper.deleteMultiple(ids)).isEqualTo(1);
    }
}
