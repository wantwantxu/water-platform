package com.bixww.auth.sys.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.auth.sys.dto.PolicyPreviewResult;
import com.bixww.auth.sys.dto.SysDataPolicyDto;
import com.bixww.auth.sys.model.SysDataPolicy;
import com.bixww.auth.sys.query.SysDataPolicyQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * ABAC数据访问策略Dao
 */
public interface SysDataPolicyDao extends BaseMapper<SysDataPolicy> {

    /**
     * 条件查询策略列表
     */
    List<SysDataPolicyDto> getList(@Param("queryParam") SysDataPolicyQuery queryParam);

    /**
     * 根据角色ID查询策略列表
     */
    List<SysDataPolicy> listByRoleId(@Param("roleId") String roleId);

    /**
     * 根据角色ID列表批量查询策略
     */
    List<SysDataPolicy> listByRoleIds(@Param("roleIds") List<String> roleIds);

    /**
     * 根据测站编码集合查询站点信息（预览用）
     */
    List<PolicyPreviewResult.StationItem> listStationsByStcds(@Param("stcds") Set<String> stcds);

    /**
     * 查询全部测站（限制条数，通配符预览用）
     */
    List<PolicyPreviewResult.StationItem> listStationsLimit(@Param("limit") int limit);

    /**
     * 统计全部测站数
     */
    long countAllStations();

    /**
     * 根据测站编码集合统计匹配站点数（预览用）
     */
    long countStationsByStcds(@Param("stcds") Set<String> stcds);
}
