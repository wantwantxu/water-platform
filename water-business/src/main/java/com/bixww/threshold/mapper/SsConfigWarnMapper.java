package com.bixww.threshold.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.threshold.model.SsConfigWarn;
import com.bixww.duty.config.ConfigStatusEnum;
import com.bixww.duty.query.ConfigWarnQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SsConfigWarnMapper extends BaseMapper<SsConfigWarn> {

    default int deleteByStcdAndWarnType(String stcd, List<String> warnType) {
        return delete(new QueryWrapperX<SsConfigWarn>().eq("stcd", stcd).in("warn_type", warnType));
    }

    default List<SsConfigWarn> list(List<String> dataTypeList) {
        return selectList(new QueryWrapperX<SsConfigWarn>().in("warn_type", dataTypeList).eq("status", ConfigStatusEnum.ENABLED.getCode()));
    }

    default List<SsConfigWarn> list(ConfigWarnQuery query) {
        return selectList(new QueryWrapperX<SsConfigWarn>()
                .eqIfPresent("warn_type", query.getWarnType())
                .eqIfPresent("stcd", query.getStcd())
                .eqIfPresent("duration", query.getDuration())
                .eq("status", ConfigStatusEnum.ENABLED.getCode()));
    }

    /**
     * 按唯一键 (stcd, warn_type, duration) 查配置，不限 status。
     * 供保存/更新判存使用：若沿用 list() 的 status=启用过滤，已停用的配置会被
     * 误判为不存在而走插入分支，撞 UNIQUE(warn_type, stcd, duration) 唯一约束。
     */
    default SsConfigWarn getByUniqueKey(String stcd, String warnType, Integer duration) {
        return selectOne(new QueryWrapperX<SsConfigWarn>()
                .eq("stcd", stcd)
                .eq("warn_type", warnType)
                .eq("duration", duration));
    }

    default int updateStatusByStcdAndWarnType(String stcd, List<String> warnType, int status) {
        SsConfigWarn entity = new SsConfigWarn();
        entity.setStatus(status);
        entity.setUpdateTime(new java.util.Date());
        return update(entity, new QueryWrapperX<SsConfigWarn>().eq("stcd", stcd).in("warn_type", warnType));
    }

}
