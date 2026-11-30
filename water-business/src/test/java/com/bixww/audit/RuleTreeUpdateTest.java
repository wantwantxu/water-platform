package com.bixww.audit;

import com.bixww.ss.dto.SsRuleActDto;
import com.bixww.ss.mapper.SsRuleActMapper;
import com.bixww.ss.model.SsRuleAct;
import com.bixww.ss.service.impl.SsRuleActServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RuleTreeUpdateTest {
    @Test
    void updatingParentWithoutChildrenPreservesExistingSubtree() {
        SsRuleActMapper mapper = mock(SsRuleActMapper.class);
        when(mapper.updateById(any(SsRuleAct.class))).thenReturn(1);
        SsRuleActServiceImpl service = new SsRuleActServiceImpl();
        ReflectionTestUtils.setField(service, "mapper", mapper);
        SsRuleActDto update = new SsRuleActDto();
        update.setId("parent");
        update.setChildren(null);

        assertThat(service.update(update)).isEqualTo(1);

        verify(mapper, never()).selectList(any());
        verify(mapper, never()).deleteBatchIds(any());
    }

    @Test
    void explicitlyEmptyChildrenStillRemoveDescendants() {
        SsRuleActMapper mapper = mock(SsRuleActMapper.class);
        when(mapper.updateById(any(SsRuleAct.class))).thenReturn(1);
        SsRuleAct child = new SsRuleAct();
        child.setId("child");
        child.setPid("parent");
        when(mapper.selectList(any())).thenReturn(Collections.singletonList(child), Collections.emptyList());
        SsRuleActServiceImpl service = new SsRuleActServiceImpl();
        ReflectionTestUtils.setField(service, "mapper", mapper);
        SsRuleActDto update = new SsRuleActDto();
        update.setId("parent");
        update.setChildren(Collections.emptyList());

        assertThat(service.update(update)).isEqualTo(1);

        verify(mapper).deleteBatchIds(Collections.singletonList("child"));
    }
}
