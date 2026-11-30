package com.bixww.sl.service;

import com.bixww.sl.dao.StZqrlBDao;
import com.bixww.sl.dao.StZvarlBDao;
import com.bixww.sl.mapper.StZqrlBMapper;
import com.bixww.sl.mapper.StZvarlBMapper;
import com.bixww.sl.model.StZqrlB;
import com.bixww.sl.model.StZvarlB;
import com.bixww.sl.service.impl.StZqrlBServiceImpl;
import com.bixww.sl.service.impl.StZvarlBServiceImpl;
import com.bixww.auth.core.context.DataScopeContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CurveDataScopeServiceTest {

    @Mock
    private StZqrlBMapper stZqrlBMapper;
    @Mock
    private StZqrlBDao stZqrlBDao;
    @Mock
    private StZvarlBMapper stZvarlBMapper;
    @Mock
    private StZvarlBDao stZvarlBDao;
    @InjectMocks
    private StZqrlBServiceImpl stZqrlBService;
    @InjectMocks
    private StZvarlBServiceImpl stZvarlBService;

    @BeforeEach
    void setUp() {
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(new MockHttpServletRequest()));
        DataScopeContext.setSuperAdmin(false);
        DataScopeContext.setAllowedStcds(Collections.singleton("A"));
    }

    @AfterEach
    void tearDown() {
        DataScopeContext.clear();
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void waterLevelDischargeCurveRejectsForeignStationWrites() {
        StZqrlB point = new StZqrlB();
        point.setStcd("B");
        point.setPtno(BigDecimal.ONE);
        point.setZ(BigDecimal.ONE);
        point.setQ(BigDecimal.ONE);

        assertThatThrownBy(() -> stZqrlBService.save(point, null, null, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("无权访问该测站");
        assertThatThrownBy(() -> stZqrlBService.delete("B", null, null, BigDecimal.ONE))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("无权访问该测站");
        assertThatThrownBy(() -> stZqrlBService.deleteCurve("B", null, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("无权访问该测站");

        verifyNoInteractions(stZqrlBMapper);
    }

    @Test
    void reservoirCurveRejectsForeignStationWrites() {
        StZvarlB point = new StZvarlB();
        point.setStcd("B");
        point.setPtno(BigDecimal.ONE);
        point.setRz(BigDecimal.ONE);
        point.setW(BigDecimal.ONE);

        assertThatThrownBy(() -> stZvarlBService.save(point, null, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("无权访问该测站");
        assertThatThrownBy(() -> stZvarlBService.delete("B", new Date(), BigDecimal.ONE))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("无权访问该测站");
        assertThatThrownBy(() -> stZvarlBService.deleteCurve("B", new Date()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("无权访问该测站");

        verifyNoInteractions(stZvarlBMapper);
    }

    @Test
    void allowedStationWritesUseExistingMapperOperations() {
        when(stZqrlBMapper.insert(any(StZqrlB.class))).thenReturn(1);
        when(stZvarlBMapper.insert(any(StZvarlB.class))).thenReturn(1);

        StZqrlB dischargePoint = new StZqrlB();
        dischargePoint.setStcd("A");
        dischargePoint.setPtno(BigDecimal.ONE);
        dischargePoint.setZ(BigDecimal.ONE);
        dischargePoint.setQ(BigDecimal.ONE);
        stZqrlBService.save(dischargePoint, null, null, null);

        StZvarlB reservoirPoint = new StZvarlB();
        reservoirPoint.setStcd("A");
        reservoirPoint.setPtno(BigDecimal.ONE);
        reservoirPoint.setRz(BigDecimal.ONE);
        reservoirPoint.setW(BigDecimal.ONE);
        stZvarlBService.save(reservoirPoint, null, null);

        verify(stZqrlBMapper).insert(dischargePoint);
        verify(stZvarlBMapper).insert(reservoirPoint);
    }

    @Test
    void curveReadsUseDataScopeAnnotatedDaos() {
        stZqrlBService.list("A");
        stZvarlBService.list("A");

        verify(stZqrlBDao).listPoints("A");
        verify(stZvarlBDao).listPoints("A");
        verifyNoInteractions(stZqrlBMapper, stZvarlBMapper);
    }
}
