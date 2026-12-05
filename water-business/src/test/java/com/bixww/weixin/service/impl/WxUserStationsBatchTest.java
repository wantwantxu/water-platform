package com.bixww.weixin.service.impl;

import com.bixww.weixin.dao.WxUserStationsDao;
import com.bixww.weixin.mapper.WxUserStationsMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collection;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class WxUserStationsBatchTest {

    private WxUserStationsServiceImpl service;
    private WxUserStationsDao dao;
    private WxUserStationsMapper mapper;

    @BeforeEach
    void setUp() {
        service = new WxUserStationsServiceImpl();
        dao = mock(WxUserStationsDao.class);
        mapper = mock(WxUserStationsMapper.class);
        ReflectionTestUtils.setField(service, "usersStationsDao", dao);
        ReflectionTestUtils.setField(service, "usersStationsMapper", mapper);
    }

    @Test
    void insertMustNormalizeAndUseOneBatchCall() {
        when(dao.insertBatch(eq("user-1"), anyCollection(), eq("0"))).thenReturn(2);

        int count = service.insert("user-1", new String[]{"A", " B ", "A", null, ""});

        assertThat(count).isEqualTo(2);
        ArgumentCaptor<Collection<String>> captor = ArgumentCaptor.forClass(Collection.class);
        verify(dao).insertBatch(eq("user-1"), captor.capture(), eq("0"));
        assertThat(captor.getValue()).containsExactly("A", "B");
        verifyNoInteractions(mapper);
    }

    @Test
    void deleteAndApproveMustUseBatchCalls() {
        when(dao.deleteByStcds(eq("user-1"), anyCollection())).thenReturn(1);
        when(dao.approveByStcds(anyCollection(), eq("1"))).thenReturn(2);

        assertThat(service.delete("user-1", new String[]{"A"})).isEqualTo(1);
        assertThat(service.batchApprove("A", "B")).isEqualTo(2);

        verify(dao).deleteByStcds(eq("user-1"), eq(Collections.singleton("A")));
        ArgumentCaptor<Collection<String>> captor = ArgumentCaptor.forClass(Collection.class);
        verify(dao).approveByStcds(captor.capture(), eq("1"));
        assertThat(captor.getValue()).containsExactly("A", "B");
    }
}
