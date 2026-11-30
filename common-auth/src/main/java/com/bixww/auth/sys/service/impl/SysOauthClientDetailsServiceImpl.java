package com.bixww.auth.sys.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bixww.auth.sys.dto.SysOauthClientDetailsDto;
import com.bixww.auth.sys.mapper.SysOauthClientDetailsMapper;
import com.bixww.auth.sys.model.SysOauthClientDetails;
import com.bixww.auth.sys.query.SysOauthClientDetailsQuery;
import com.bixww.auth.sys.service.SysOauthClientDetailsService;
import com.bixww.xcommon.util.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * OAuth2 客户端信息 ServiceImpl。
 *
 * 通过本地 Mapper 查询 ss_sys_oauth_client_details / ss_sys_oauth_client_details 表。
 *
 * @author water-platform
 */
@Service
public class SysOauthClientDetailsServiceImpl implements SysOauthClientDetailsService {

    @Autowired
    private SysOauthClientDetailsMapper sysOauthClientDetailsMapper;

    @Override
    public SysOauthClientDetailsDto get(String clientId) {
        return getByClientId(clientId);
    }

    @Override
    public SysOauthClientDetailsDto getByClientId(String clientId) {
        SysOauthClientDetails entity = sysOauthClientDetailsMapper.selectById(clientId);
        if (entity == null) {
            return null;
        }
        return convert(entity);
    }

    @Override
    public List<SysOauthClientDetailsDto> list(SysOauthClientDetailsQuery query) {
        QueryWrapper<SysOauthClientDetails> wrapper = new QueryWrapper<>();
        if (query != null && StringUtils.isNotBlank(query.getClientId())) {
            wrapper.like("client_id", query.getClientId());
        }
        List<SysOauthClientDetails> entities = sysOauthClientDetailsMapper.selectList(wrapper);
        return entities.stream().map(this::convert).collect(Collectors.toList());
    }

    @Override
    public List<SysOauthClientDetailsDto> list() {
        return list(null);
    }

    @Override
    public int save(SysOauthClientDetailsDto dto) {
        if (dto == null || StringUtils.isBlank(dto.getClientId())) {
            return 0;
        }
        SysOauthClientDetails existing = sysOauthClientDetailsMapper.selectById(dto.getClientId());
        if (existing != null) {
            return 0;
        }
        return sysOauthClientDetailsMapper.insert(toEntity(dto));
    }

    @Override
    public int update(SysOauthClientDetailsDto dto) {
        if (dto == null || StringUtils.isBlank(dto.getClientId())) {
            return 0;
        }
        return sysOauthClientDetailsMapper.updateById(toEntity(dto));
    }

    @Override
    public int delete(String clientId) {
        if (StringUtils.isBlank(clientId)) {
            return 0;
        }
        return sysOauthClientDetailsMapper.deleteById(clientId);
    }

    @Override
    public int deleteMultiple(List<String> clientIds) {
        if (clientIds == null || clientIds.isEmpty()) {
            return 0;
        }
        return sysOauthClientDetailsMapper.deleteBatchIds(clientIds);
    }

    private SysOauthClientDetailsDto convert(SysOauthClientDetails entity) {
        SysOauthClientDetailsDto dto = new SysOauthClientDetailsDto();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    private SysOauthClientDetails toEntity(SysOauthClientDetailsDto dto) {
        SysOauthClientDetails entity = new SysOauthClientDetails();
        BeanUtils.copyProperties(dto, entity);
        return entity;
    }
}
