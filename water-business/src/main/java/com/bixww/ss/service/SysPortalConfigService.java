package com.bixww.ss.service;

import com.bixww.ss.model.SysPortalConfig;
import com.bixww.ss.query.SysPortalConfigQuery;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface SysPortalConfigService {

    int save(SysPortalConfigQuery query);

    int update(SysPortalConfigQuery query);

    int delete(BigDecimal id);

    int deleteMultiple(BigDecimal[] ids);

    List<SysPortalConfig> list(SysPortalConfigQuery query);

    /**
     * 按系统编码取全部参数，返回 configKey → configValue 的映射，供前端门户应用直接读取。
     *
     * @param systemCode 系统编码（如 hydrolink）
     * @return key→value 映射
     */
    Map<String, String> getBySystem(String systemCode);
}
