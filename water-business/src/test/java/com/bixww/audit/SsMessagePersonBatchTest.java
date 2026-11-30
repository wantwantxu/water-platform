package com.bixww.audit;

import com.bixww.ss.dao.SsMessagePersonDao;
import com.bixww.ss.dto.SsMessagePersonDto;
import com.bixww.ss.mapper.SsMessagePersonMapper;
import com.bixww.ss.service.impl.SsMessagePersonServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class SsMessagePersonBatchTest {

    @Mock
    private SsMessagePersonMapper mapper;
    @Mock
    private SsMessagePersonDao dao;
    @InjectMocks
    private SsMessagePersonServiceImpl service;

    @BeforeEach
    void resetMocks() {
        org.mockito.Mockito.clearInvocations(mapper, dao);
    }

    @Test
    void nullPayloadDoesNotAccessDatabase() {
        assertThat(service.batchTagging(null)).isZero();
        assertThat(service.batchUnTagging(null)).isZero();
        verifyNoInteractions(mapper, dao);
    }

    @Test
    void emptyIdsDoNotAccessDatabase() {
        SsMessagePersonDto dto = new SsMessagePersonDto();
        dto.setIds(Collections.emptyList());
        dto.setTagIds("tag-a");

        assertThat(service.batchTagging(dto)).isZero();
        assertThat(service.batchUnTagging(dto)).isZero();
        verifyNoInteractions(mapper, dao);
    }
}
