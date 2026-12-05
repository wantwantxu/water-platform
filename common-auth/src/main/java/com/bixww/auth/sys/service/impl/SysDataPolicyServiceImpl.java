package com.bixww.auth.sys.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.bixww.auth.abac.cache.PolicyCacheManager;
import com.bixww.auth.abac.engine.PolicyEvaluator;
import com.bixww.auth.abac.engine.PolicyExpressionValidator;
import com.bixww.auth.sys.dao.SysDataPolicyDao;
import com.bixww.auth.sys.dto.PolicyPreviewResult;
import com.bixww.auth.sys.dto.SysDataPolicyDto;
import com.bixww.auth.sys.model.SysDataPolicy;
import com.bixww.auth.sys.query.SysDataPolicyQuery;
import com.bixww.auth.sys.service.SysDataPolicyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * ABAC数据访问策略ServiceImpl
 */
@Service
public class SysDataPolicyServiceImpl implements SysDataPolicyService {

    private static final Logger log = LoggerFactory.getLogger(SysDataPolicyServiceImpl.class);

    @Autowired
    private SysDataPolicyDao sysDataPolicyDao;

    @Autowired(required = false)
    private PolicyEvaluator policyEvaluator;

    @Autowired(required = false)
    private PolicyCacheManager policyCacheManager;

    @Autowired(required = false)
    private PolicyExpressionValidator policyExpressionValidator;

    @Override
    public List<SysDataPolicyDto> list(SysDataPolicyQuery query) {
        return sysDataPolicyDao.getList(query);
    }

    @Override
    public SysDataPolicy getById(String id) {
        return sysDataPolicyDao.selectById(id);
    }

    @Override
    public List<SysDataPolicy> listByRoleId(String roleId) {
        return sysDataPolicyDao.listByRoleId(roleId);
    }

    @Override
    public List<SysDataPolicy> listByRoleIds(List<String> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return Collections.emptyList();
        }
        return sysDataPolicyDao.listByRoleIds(roleIds);
    }

    @Override
    public int insert(SysDataPolicyDto dto) {
        validateExpression(dto.getExpression());
        SysDataPolicy policy = new SysDataPolicy();
        policy.setId(UUID.randomUUID().toString().replace("-", ""));
        policy.setName(dto.getName());
        policy.setDescription(dto.getDescription());
        policy.setExpression(dto.getExpression());
        policy.setPriority(dto.getPriority() != null ? dto.getPriority() : 0);
        policy.setEffect(dto.getEffect() != null ? dto.getEffect() : "ALLOW");
        // 策略可先不绑角色；角色一对多在角色管理中分配
        String roleId = dto.getRoleId();
        policy.setRoleId(roleId != null && !roleId.isEmpty() ? roleId : null);
        policy.setCreateTime(new Date());
        policy.setUpdateTime(new Date());
        int count = sysDataPolicyDao.insert(policy);
        // 策略变更后刷新缓存
        notifyCacheRefresh(policy.getRoleId());
        return count;
    }

    @Override
    public int update(SysDataPolicyDto dto) {
        SysDataPolicy policy = sysDataPolicyDao.selectById(dto.getId());
        if (policy == null) {
            return 0;
        }
        String oldRoleId = policy.getRoleId();
        if (dto.getName() != null) policy.setName(dto.getName());
        if (dto.getDescription() != null) policy.setDescription(dto.getDescription());
        if (dto.getExpression() != null) {
            validateExpression(dto.getExpression());
            policy.setExpression(dto.getExpression());
        }
        if (dto.getPriority() != null) policy.setPriority(dto.getPriority());
        if (dto.getEffect() != null) policy.setEffect(dto.getEffect());

        boolean clearRole = dto.getRoleId() != null && dto.getRoleId().isEmpty();
        String newRoleId = clearRole ? null : dto.getRoleId();
        if (dto.getRoleId() != null) {
            policy.setRoleId(newRoleId);
        }
        policy.setUpdateTime(new Date());

        int count;
        if (clearRole) {
            // updateById 默认忽略 null，解除关联需显式 set null
            LambdaUpdateWrapper<SysDataPolicy> uw = new LambdaUpdateWrapper<>();
            uw.eq(SysDataPolicy::getId, policy.getId())
                    .set(SysDataPolicy::getName, policy.getName())
                    .set(SysDataPolicy::getDescription, policy.getDescription())
                    .set(SysDataPolicy::getExpression, policy.getExpression())
                    .set(SysDataPolicy::getPriority, policy.getPriority())
                    .set(SysDataPolicy::getEffect, policy.getEffect())
                    .set(SysDataPolicy::getRoleId, null)
                    .set(SysDataPolicy::getUpdateTime, policy.getUpdateTime());
            count = sysDataPolicyDao.update(null, uw);
        } else {
            count = sysDataPolicyDao.updateById(policy);
        }

        notifyCacheRefresh(oldRoleId);
        if (newRoleId != null && !newRoleId.equals(oldRoleId)) {
            notifyCacheRefresh(newRoleId);
        }
        return count;
    }

    @Override
    public int delete(String id) {
        SysDataPolicy policy = sysDataPolicyDao.selectById(id);
        if (policy == null) {
            return 0;
        }
        int count = sysDataPolicyDao.deleteById(id);
        // 策略删除后刷新缓存
        notifyCacheRefresh(policy.getRoleId());
        return count;
    }

    @Override
    public int deleteByRoleId(String roleId) {
        List<SysDataPolicy> policies = sysDataPolicyDao.listByRoleId(roleId);
        int count = 0;
        for (SysDataPolicy policy : policies) {
            count += sysDataPolicyDao.deleteById(policy.getId());
        }
        // 刷新该角色缓存
        notifyCacheRefresh(roleId);
        return count;
    }

    @Override
    public PolicyPreviewResult previewExpression(String expression, int limit) {
        if (expression == null || expression.trim().isEmpty()) {
            return PolicyPreviewResult.error("表达式不能为空");
        }
        if (policyEvaluator == null) {
            return PolicyPreviewResult.error("策略引擎未初始化");
        }
        try {
            Set<String> matchedStcds = policyEvaluator.previewExpression(expression.trim());
            if (matchedStcds == null) {
                // 通配符 *，匹配全部站点
                long total = countAllStations();
                List<PolicyPreviewResult.StationItem> stations = listAllStations(limit);
                return PolicyPreviewResult.success(total, stations);
            }
            if (matchedStcds.isEmpty()) {
                return PolicyPreviewResult.success(0, Collections.emptyList());
            }
            // 查询站点详情
            long count = sysDataPolicyDao.countStationsByStcds(matchedStcds);
            Set<String> limitedStcds = matchedStcds.stream().limit(limit).collect(Collectors.toSet());
            List<PolicyPreviewResult.StationItem> stations = sysDataPolicyDao.listStationsByStcds(limitedStcds);
            return PolicyPreviewResult.success(count, stations);
        } catch (Exception e) {
            log.error("策略表达式预览失败: {}", expression, e);
            return PolicyPreviewResult.error("表达式解析失败: " + e.getMessage());
        }
    }

    @Override
    public PolicyPreviewResult previewByRoleId(String roleId, int limit) {
        if (roleId == null || roleId.trim().isEmpty()) {
            return PolicyPreviewResult.error("角色ID不能为空");
        }
        if (policyEvaluator == null) {
            return PolicyPreviewResult.error("策略引擎未初始化");
        }
        try {
            Set<String> matchedStcds = policyEvaluator.evaluate(Collections.singletonList(roleId));
            if (matchedStcds == null) {
                // 超级管理员，匹配全部站点
                long total = countAllStations();
                List<PolicyPreviewResult.StationItem> stations = listAllStations(limit);
                return PolicyPreviewResult.success(total, stations);
            }
            if (matchedStcds.isEmpty()) {
                return PolicyPreviewResult.success(0, Collections.emptyList());
            }
            long count = sysDataPolicyDao.countStationsByStcds(matchedStcds);
            Set<String> limitedStcds = matchedStcds.stream().limit(limit).collect(Collectors.toSet());
            List<PolicyPreviewResult.StationItem> stations = sysDataPolicyDao.listStationsByStcds(limitedStcds);
            return PolicyPreviewResult.success(count, stations);
        } catch (Exception e) {
            log.error("角色策略预览失败: roleId={}", roleId, e);
            return PolicyPreviewResult.error("策略求值失败: " + e.getMessage());
        }
    }

    // ---- 内部方法 ----

    /**
     * 保存前校验表达式，避免非法策略进入数据库并在求值时被 fail-closed。
     */
    private void validateExpression(String expression) {
        if (policyExpressionValidator != null) {
            policyExpressionValidator.validate(expression);
        }
    }

    /**
     * 通知缓存刷新
     */
    private void notifyCacheRefresh(String roleId) {
        if (policyCacheManager != null && roleId != null) {
            policyCacheManager.notifyPolicyChange(roleId);
        }
    }

    /**
     * 统计全部站点数（通配符场景用）
     */
    private long countAllStations() {
        try {
            return sysDataPolicyDao.countAllStations();
        } catch (Exception e) {
            log.error("统计全部站点数失败", e);
            return 0;
        }
    }

    /**
     * 查询全部站点列表（通配符场景用，限制数量）——走 st_stbprp_b 真实数据
     */
    private List<PolicyPreviewResult.StationItem> listAllStations(int limit) {
        try {
            int safeLimit = Math.max(1, Math.min(limit, 5000));
            return sysDataPolicyDao.listStationsLimit(safeLimit);
        } catch (Exception e) {
            log.error("查询全部站点失败", e);
            return Collections.emptyList();
        }
    }
}
