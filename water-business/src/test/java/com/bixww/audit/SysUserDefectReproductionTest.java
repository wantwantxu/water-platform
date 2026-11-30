package com.bixww.audit;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.bixww.auth.sys.controller.SysUserController;
import com.bixww.auth.sys.dto.SysUserDto;
import com.bixww.auth.sys.mapper.SysUserMapper;
import com.bixww.auth.sys.model.SysUser;
import com.bixww.auth.sys.model.SysUsersDepts;
import com.bixww.auth.sys.model.SysUsersRoles;
import com.bixww.auth.sys.service.SysUserService;
import com.bixww.auth.sys.service.SysUsersDeptsService;
import com.bixww.auth.sys.service.SysUsersRolesService;
import com.bixww.auth.sys.service.impl.SysUserServiceImpl;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class SysUserDefectReproductionTest {
    @Test
    void clearFieldRejectsClientControlledTextBeforeBuildingUpdateClause() {
        SysUserMapper mapper = mock(SysUserMapper.class);
        SysUserServiceImpl service = new SysUserServiceImpl();
        ReflectionTestUtils.setField(service, "sysUserMapper", mapper);

        assertThatThrownBy(() -> service.clearField("AUDIT_USER", "email=NULL, password=NULL --"))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(mapper);
    }

    @Test
    void clearFieldAllowsOnlyProfileColumns() {
        SysUserMapper mapper = mock(SysUserMapper.class);
        SysUserServiceImpl service = new SysUserServiceImpl();
        ReflectionTestUtils.setField(service, "sysUserMapper", mapper);

        service.clearField("AUDIT_USER", "phone");

        ArgumentCaptor<UpdateWrapper<SysUser>> wrapper = ArgumentCaptor.forClass(UpdateWrapper.class);
        verify(mapper).update(any(), wrapper.capture());
        assertThat(wrapper.getValue().getSqlSet()).startsWith("phone=");
        assertThat(wrapper.getValue().getSqlSegment()).contains("id =");
        assertThat(wrapper.getValue().getParamNameValuePairs().values())
                .containsExactlyInAnyOrder(null, "AUDIT_USER");
    }

    @Test
    void infoReturnsFailureWhenUserIsMissing() {
        SysUserService service = mock(SysUserService.class);
        SysUserController controller = new SysUserController();
        ReflectionTestUtils.setField(controller, "sysUserService", service);
        when(service.getByUsername("missing")).thenReturn(null);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(new User("missing", "x", Collections.emptyList()), null, Collections.emptyList()));
        try {
            assertThat(controller.info().getCode()).isNotEqualTo(200);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void updateControllerLeavesAssociationWritesToTransactionalService() {
        SysUserService service = mock(SysUserService.class);
        SysUsersDeptsService depts = mock(SysUsersDeptsService.class);
        SysUsersRolesService roles = mock(SysUsersRolesService.class);
        SysUserController controller = new SysUserController();
        ReflectionTestUtils.setField(controller, "sysUserService", service);
        ReflectionTestUtils.setField(controller, "sysUsersDeptsService", depts);
        ReflectionTestUtils.setField(controller, "sysUsersRolesService", roles);

        SysUserDto dto = new SysUserDto();
        dto.setId("AUDIT_USER");
        dto.setDeptId("D2");
        dto.setRoleId("R2");
        when(service.update(dto)).thenReturn(1);

        assertThat(controller.update(dto).getResult()).isEqualTo(1);

        verify(service).update(dto);
        verifyNoInteractions(depts, roles);
    }
}
