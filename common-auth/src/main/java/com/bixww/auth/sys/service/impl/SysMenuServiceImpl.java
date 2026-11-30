package com.bixww.auth.sys.service.impl;

import com.bixww.auth.sys.convert.SysMenuConvert;
import com.bixww.auth.sys.dao.SysMenuDao;
import com.bixww.auth.sys.dto.SysMenuDto;
import com.bixww.auth.sys.mapper.SysMenuMapper;
import com.bixww.auth.sys.mapper.SysSystemMapper;
import com.bixww.auth.sys.model.SysSystem;
import com.bixww.auth.sys.query.SysMenuQuery;
import com.bixww.auth.sys.service.SysMenuService;
import com.bixww.xcommon.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author water-platform
 * @description 系统菜单ServiceImpl
 * @date 2020-04-18 10:11:50
 */
@Service
public class SysMenuServiceImpl implements SysMenuService {
    @Autowired
    private SysMenuMapper sysMenuMapper;
    @Autowired
    private SysMenuDao sysMenuDao;
    @Autowired
    private SysSystemMapper sysSystemMapper;

    /**
     * 获取所有
     */
    @Override
    public List<SysMenuDto> list(SysMenuQuery query) {
        List<SysMenuDto> sysMenuDtos = SysMenuConvert.INSTANCE.convert(sysMenuMapper.list(query));
        // 填充sysName
        fillSysName(sysMenuDtos);
        return sysMenuDtos;
    }

    /**
     * 填充菜单的系统名称
     */
    private void fillSysName(List<SysMenuDto> menuDtos) {
        if (menuDtos == null || menuDtos.isEmpty()) {
            return;
        }
        List<SysSystem> systems = sysSystemMapper.selectList(null);
        Map<String, String> sysNameMap = systems.stream()
                .filter(s -> s.getId() != null && s.getName() != null)
                .collect(Collectors.toMap(SysSystem::getId, SysSystem::getName, (a, b) -> a));
        for (SysMenuDto dto : menuDtos) {
            if (dto.getSysId() != null && dto.getSysName() == null) {
                dto.setSysName(sysNameMap.get(dto.getSysId()));
            }
        }
    }

    /**
     * 创建
     */
  @Override
    public int insert(SysMenuDto sysMenuDto) {
        if(StringUtils.isBlank(sysMenuDto.getPid())){
            sysMenuDto.setPid("0");
        }
        if (StringUtils.isBlank(sysMenuDto.getId())) {
            sysMenuDto.setId(java.util.UUID.randomUUID().toString().replace("-", ""));
        }
        return sysMenuMapper.insert(SysMenuConvert.INSTANCE.convert(sysMenuDto));
    }

    /**
     * 删除
     */
    @Override
    public int delete(SysMenuQuery query) {
        return sysMenuMapper.deleteById(query.getId());
    }

    /**
     *删除多项
     */
    @Override
    public int deleteMultiple(ArrayList<String> menuList) {
        int result = sysMenuMapper.deleteMultiple(menuList);
        return result;
    }

    /**
     * 修改
     */
    @Override
    public int update(SysMenuDto sysMenuDto) {
        return sysMenuMapper.updateById(SysMenuConvert.INSTANCE.convert(sysMenuDto));
    }
}
