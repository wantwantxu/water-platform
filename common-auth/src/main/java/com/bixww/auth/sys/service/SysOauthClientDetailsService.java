package com.bixww.auth.sys.service;

import com.bixww.auth.sys.dto.SysOauthClientDetailsDto;
import com.bixww.auth.sys.query.SysOauthClientDetailsQuery;

import java.util.List;

/**
 * OAuth2 客户端信息 Service。
 *
 * 提供按 clientId 查询客户端配置的本地能力，替代原先 feign 远程调用。
 *
 * @author water-platform
 */
public interface SysOauthClientDetailsService {

    /**
     * 按 clientId 查询客户端信息（返回 DTO）。
     * 供 SysUserController.ssoLogin 使用。
     *
     * @param clientId 客户端 ID
     * @return 客户端信息 DTO，不存在时返回 null
     */
    SysOauthClientDetailsDto get(String clientId);

    /**
     * 按 clientId 查询客户端信息（返回 DTO）。
     * 与 {@link #get(String)} 等价，命名更明确，供本地化认证流程（RegisteredClientRepository）使用。
     *
     * @param clientId 客户端 ID
     * @return 客户端信息 DTO，不存在时返回 null
     */
    SysOauthClientDetailsDto getByClientId(String clientId);

    /**
     * 查询客户端列表（支持按 clientId 模糊过滤）。
     *
     * @param query 查询条件
     * @return 客户端信息 DTO 列表
     */
    List<SysOauthClientDetailsDto> list(SysOauthClientDetailsQuery query);

    /**
     * 查询全部客户端。
     *
     * @return 客户端信息 DTO 列表
     */
    List<SysOauthClientDetailsDto> list();

    /**
     * 新增客户端。
     */
    int save(SysOauthClientDetailsDto dto);

    /**
     * 更新客户端。
     */
    int update(SysOauthClientDetailsDto dto);

    /**
     * 按 clientId 删除。
     */
    int delete(String clientId);

    /**
     * 批量删除。
     */
    int deleteMultiple(List<String> clientIds);
}
