package com.bixww.auth.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.auth.sys.model.SysOauthClientDetails;

/**
 * OAuth2 客户端 Mapper，提供按 clientId 查询客户端信息的能力。
 *
 * 替代原先通过 feign 远程调用 auth-sys 的 RemoteClientDetailsService。
 *
 * @author water-platform
 */
public interface SysOauthClientDetailsMapper extends BaseMapper<SysOauthClientDetails> {
}
