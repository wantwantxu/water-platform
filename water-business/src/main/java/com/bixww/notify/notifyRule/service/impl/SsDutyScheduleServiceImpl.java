package com.bixww.notify.notifyRule.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bixww.notify.notifyRule.dto.DutyImportDTO;
import com.bixww.notify.notifyRule.mapper.SsDutyScheduleMapper;
import com.bixww.notify.notifyRule.model.SsDutySchedule;
import com.bixww.notify.notifyRule.model.SsPersonnelInfo;
import com.bixww.notify.notifyRule.query.DutyScheduleQuery;
import com.bixww.notify.notifyRule.service.SsDutyScheduleService;
import com.bixww.notify.notifyRule.service.SsPersonnelInfoService;
import com.bixww.xcommon.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SsDutyScheduleServiceImpl implements SsDutyScheduleService {
    @Autowired
    private SsDutyScheduleMapper mapper;
    @Autowired
    private SsPersonnelInfoService ssPersonnelInfoService;

    @Override
    public List<SsDutySchedule> listDutyPersonnel() {
        // 获取当天日期（去掉时间部分）
        LocalDate today = LocalDate.now();
        Date todayDate = Date.from(today.atStartOfDay(ZoneId.systemDefault()).toInstant());
        return mapper.listDutyPersonnel(todayDate);
    }

    public List<SsDutySchedule> getByDateAndPersonnelId(Date scheduleDate, Integer personnelId) {
        DutyScheduleQuery query = new DutyScheduleQuery();
        query.setScheduleDate(scheduleDate);
        query.setPersonnelId(personnelId);
        return list(query);
    }

    @Override
    public SsDutySchedule get(Integer id) {
        return mapper.selectById(id);
    }

    @Override
    public List<SsDutySchedule> list(DutyScheduleQuery query) {
        return mapper.list(query);
    }

    @Override
    public int save(SsDutySchedule tag) {
        normalizeAndValidate(tag, false);
        ensureUniqueDateRole(tag, null);
        return mapper.insert(tag);
    }

    @Override
    public int update(SsDutySchedule tag) {
        normalizeAndValidate(tag, true);
        ensureUniqueDateRole(tag, tag.getId());
        return mapper.updateById(tag);
    }

    @Override
    public int delete(Integer id) {
        return mapper.deleteById(id);
    }

    public void saveImportData(DutyImportDTO dto, Date scheduleDate) {
        // 1. 基础校验
        if (StringUtils.isBlank(dto.getFullName())) {
            throw new IllegalArgumentException("姓名不能为空");
        }

        // 2. 业务校验
        SsPersonnelInfo personnel = ssPersonnelInfoService.getByNameAndPhone(dto.getFullName(), dto.getPhone());
        if (personnel == null) {
            throw new IllegalArgumentException("人员不存在: " + dto.getFullName());
        }

        Date dutyDate = scheduleDate != null ? scheduleDate : dto.getDutyDate();
        if (dutyDate == null) {
            throw new IllegalArgumentException("值班日期不能为空");
        }
        String dutyRole = normalizeRole(dto.getDutyRole());
        if (StringUtils.isBlank(dutyRole)) {
            throw new IllegalArgumentException("值班角色不能为空");
        }

        // 3. 检查是否已排班（同一天同角色仅允许一条）
        long roleCount = mapper.selectCount(new LambdaQueryWrapper<SsDutySchedule>()
                .eq(SsDutySchedule::getTm, dutyDate)
                .eq(SsDutySchedule::getDutyRole, dutyRole));
        if (roleCount > 0) {
            throw new IllegalArgumentException("该日期该角色已排班");
        }

        // 同一天同人重复排班校验
        List<SsDutySchedule> exists = getByDateAndPersonnelId(
                scheduleDate != null ? scheduleDate : dto.getDutyDate(),
                personnel.getId());
        if (exists != null && !exists.isEmpty()) {
            throw new IllegalArgumentException("该人员已排班");
        }

        // 4. 保存数据
        SsDutySchedule schedule = new SsDutySchedule();
        schedule.setTm(dutyDate);
        schedule.setPersonnelId(personnel.getId());
        schedule.setPersonnelName(personnel.getFullName());
        schedule.setPersonnelTel(personnel.getTel());
        schedule.setDutyRole(dutyRole);
        schedule.setStatus("normal");
        schedule.setIsManuallyAdjusted(0);

        mapper.insert(schedule);
    }

    public List<Map<String, Object>> dynamicConvertToPivotTable(List<SsDutySchedule> records) {
        // 获取所有角色类型
        Set<String> roles = records.stream()
                .map(SsDutySchedule::getDutyRole)
                .collect(Collectors.toSet());

        // 按日期分组
        Map<Date, Map<String, List<String>>> dateGroup = records.stream()
                .collect(Collectors.groupingBy(
                        SsDutySchedule::getTm,
                        Collectors.groupingBy(
                                SsDutySchedule::getDutyRole,
                                Collectors.mapping(SsDutySchedule::getPersonnelName, Collectors.toList())
                        )
                ));

        // 构建动态列
        return dateGroup.entrySet().stream()
                .map(entry -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("日期", entry.getKey());

                    Map<String, List<String>> roleMap = entry.getValue();
                    roles.forEach(role ->
                            row.put(role, String.join(",", roleMap.getOrDefault(role, Collections.emptyList())))
                    );

                    return row;
                })
                .sorted(Comparator.comparing(m -> (Date) m.get("日期")))
                .collect(Collectors.toList());
    }

    private void normalizeAndValidate(SsDutySchedule tag, boolean checkId) {
        if (tag == null) {
            throw new IllegalArgumentException("参数不能为空");
        }
        if (checkId && tag.getId() == null) {
            throw new IllegalArgumentException("id不能为空");
        }
        if (tag.getTm() == null) {
            throw new IllegalArgumentException("值班日期不能为空");
        }
        tag.setTm(normalizeDutyDate(tag.getTm()));
        String role = normalizeRole(tag.getDutyRole());
        if (StringUtils.isBlank(role)) {
            throw new IllegalArgumentException("值班角色不能为空");
        }
        tag.setDutyRole(role);
        if (StringUtils.isBlank(tag.getStatus())) {
            tag.setStatus("normal");
        }
        if (tag.getIsManuallyAdjusted() == null) {
            tag.setIsManuallyAdjusted(0);
        }
    }

    private Date normalizeDutyDate(Date tm) {
        LocalDate day = tm.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return Date.from(day.atTime(12, 0, 0).atZone(ZoneId.systemDefault()).toInstant());
    }

    private void ensureUniqueDateRole(SsDutySchedule tag, Integer excludeId) {
        LocalDate day = tag.getTm().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        Date dayStart = Date.from(day.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date dayEnd = Date.from(day.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());

        LambdaQueryWrapper<SsDutySchedule> wrapper = new LambdaQueryWrapper<SsDutySchedule>()
                .ge(SsDutySchedule::getTm, dayStart)
                .lt(SsDutySchedule::getTm, dayEnd)
                .eq(SsDutySchedule::getDutyRole, tag.getDutyRole());
        if (excludeId != null) {
            wrapper.ne(SsDutySchedule::getId, excludeId);
        }
        long count = mapper.selectCount(wrapper);
        if (count > 0) {
            throw new IllegalArgumentException("同一天同角色已存在排班，请改为编辑/调班");
        }
    }

    private String normalizeRole(String rawRole) {
        String role = StringUtils.isBlank(rawRole) ? "" : rawRole.trim().toUpperCase(Locale.ROOT);
        if ("LEADER".equals(role) || role.contains("带班")) return "LEADER";
        if ("MAIN".equals(role) || role.contains("主班")) return "MAIN";
        if ("DEPUTY".equals(role) || role.contains("副班")) return "DEPUTY";
        return role;
    }
}
