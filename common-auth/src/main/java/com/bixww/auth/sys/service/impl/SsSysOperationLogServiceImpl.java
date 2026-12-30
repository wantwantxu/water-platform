package com.bixww.auth.sys.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bixww.xcommon.vo.Page;
import com.bixww.auth.sys.mapper.SsSysOperationLogMapper;
import com.bixww.auth.sys.model.SsSysOperationLog;
import com.bixww.auth.sys.query.SsSysOperationLogQuery;
import com.bixww.auth.sys.service.SsSysOperationLogService;
import com.bixww.xcommon.vo.IPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class SsSysOperationLogServiceImpl implements SsSysOperationLogService {
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter ISO_DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Autowired
    private SsSysOperationLogMapper mapper;

    @Override
    public int saveLoginLog(SsSysOperationLog ssSysOperationLog) {
        return mapper.insert(ssSysOperationLog);
    }

    @Override
    public int save(SsSysOperationLog ssSysOperationLog) {
        return mapper.insert(ssSysOperationLog);
    }

    @Override
    public int count(String username, String status) {
        // 查询当天或最近一段时间该用户登录失败次数
        LambdaQueryWrapper<SsSysOperationLog> query = new LambdaQueryWrapper<>();
        query.eq(SsSysOperationLog::getUsername, username)
                .eq(SsSysOperationLog::getStatus, status)
                .ge(SsSysOperationLog::getCreateTime, LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0));
        return Math.toIntExact(mapper.selectCount(query)); // count 返回 long，转 int
    }

    @Override
    public IPage<SsSysOperationLog> listPage(SsSysOperationLogQuery query) {
        long pageNo = resolvePositive(query == null ? null : firstNonNull(query.getPageNo(), query.getCurrent()), 1L);
        long pageSize = Math.min(resolvePositive(query == null ? null : firstNonNull(query.getPageSize(), query.getSize()), 10L), 200L);

        LambdaQueryWrapper<SsSysOperationLog> wrapper = new LambdaQueryWrapper<>();
        if (query != null) {
            if (StringUtils.hasText(query.getUsername())) {
                wrapper.like(SsSysOperationLog::getUsername, query.getUsername().trim());
            }
            if (StringUtils.hasText(query.getIpAddress())) {
                wrapper.like(SsSysOperationLog::getIpAddress, query.getIpAddress().trim());
            }
            if (StringUtils.hasText(query.getModule())) {
                wrapper.eq(SsSysOperationLog::getModule, query.getModule().trim());
            }
            if (StringUtils.hasText(query.getOperation())) {
                wrapper.like(SsSysOperationLog::getOperation, query.getOperation().trim());
            }
            if (StringUtils.hasText(query.getRequestMethod())) {
                wrapper.eq(SsSysOperationLog::getRequestMethod, query.getRequestMethod().trim());
            }
            if (StringUtils.hasText(query.getLogType())) {
                wrapper.eq(SsSysOperationLog::getLogType, query.getLogType().trim());
            }
            if (StringUtils.hasText(query.getStatus())) {
                wrapper.eq(SsSysOperationLog::getStatus, query.getStatus().trim());
            }
            LocalDateTime startTime = parseDateTime(query.getStartTime(), false);
            if (startTime != null) {
                wrapper.ge(SsSysOperationLog::getCreateTime, startTime);
            }
            LocalDateTime endTime = parseDateTime(query.getEndTime(), true);
            if (endTime != null) {
                wrapper.le(SsSysOperationLog::getCreateTime, endTime);
            }
        }

        long total = mapper.selectCount(wrapper);
        long offset = (pageNo - 1) * pageSize;
        wrapper.orderByDesc(SsSysOperationLog::getCreateTime).orderByDesc(SsSysOperationLog::getId);
        wrapper.last("LIMIT " + pageSize + " OFFSET " + offset);
        List<SsSysOperationLog> records = mapper.selectList(wrapper);

        Page<SsSysOperationLog> page = new Page<>(pageNo, pageSize, total);
        page.setRecords(records);
        return page;
    }

    private static Long firstNonNull(Long first, Long second) {
        return first != null ? first : second;
    }

    private static long resolvePositive(Long value, long defaultValue) {
        return value != null && value > 0 ? value : defaultValue;
    }

    /**
     * 解析时间参数，兼容 "yyyy-MM-dd HH:mm:ss"、"yyyy-MM-dd'T'HH:mm:ss"、"yyyy-MM-dd"。
     * 仅传日期时，开始时间取当天 00:00:00，结束时间取当天 23:59:59。
     */
    private static LocalDateTime parseDateTime(String value, boolean endOfDay) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        String text = value.trim();
        try {
            if (text.length() == 10) {
                LocalDate date = LocalDate.parse(text, DATE_FORMATTER);
                return endOfDay ? date.atTime(23, 59, 59) : date.atStartOfDay();
            }
            if (text.contains("T")) {
                return LocalDateTime.parse(text, ISO_DATE_TIME_FORMATTER);
            }
            return LocalDateTime.parse(text, DATE_TIME_FORMATTER);
        } catch (Exception ignored) {
            return null;
        }
    }
}
