/*
package com.bixww.auth.sys.config;

import com.bixww.auth.oauth.component.DynamicSecurityService;
import com.bixww.auth.sys.dto.SysMenuDto;
import com.bixww.auth.sys.service.impl.SysUserManager;
import com.bixww.auth.sys.query.SysMenuQuery;
import com.bixww.auth.sys.service.SysMenuService;
import com.bixww.auth.sys.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.ConfigAttribute;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SysSecurityConfig {
    @Autowired
    private SysUserService sysUserService;
    @Autowired
    private SysUserManager sysUserManager;
    @Autowired
    private SysMenuService sysMenuService;
    

    @Bean
    public UserDetailsService userDetailsService() {
        //获取登录用户信息
        return username -> sysUserManager.getAdminUserDetail(username);
    }

    @Bean
    public DynamicSecurityService dynamicSecurityService() {
        return new DynamicSecurityService() {
            @Override
            public Map<String, ConfigAttribute> loadDataSource() {
                Map<String, ConfigAttribute> map = new ConcurrentHashMap<>();
                List<SysMenuDto> sysMenuList = sysMenuService.list(new SysMenuQuery());
                for (SysMenuDto sysMenuDto : sysMenuList) {
                    if (null == sysMenuDto.getPath()) {
                        continue;
                    }
                    map.put(sysMenuDto.getPath(), new org.springframework.security.access.SecurityConfig(sysMenuDto.getId() + ":" + sysMenuDto.getName()));
                }
                return map;
            }
        };
    }
}
*/
