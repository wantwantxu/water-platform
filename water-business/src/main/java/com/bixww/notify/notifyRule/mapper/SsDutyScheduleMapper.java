package com.bixww.notify.notifyRule.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.notify.notifyRule.model.SsDutySchedule;
import com.bixww.notify.notifyRule.query.DutyScheduleQuery;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface SsDutyScheduleMapper extends BaseMapper<SsDutySchedule> {

    List<SsDutySchedule> list(@Param("query") DutyScheduleQuery query);

    /**
     * 获取当天所有值班人员
     * @param date 查询日期
     * @return 值班人员列表
     */
    List<SsDutySchedule> listDutyPersonnel(@Param("date") Date date);

    /**
     * 获取指定日期范围内的值班数据（已按日期和角色分组）
     */
    List<Map<String, String>> selectDutyForExport(@Param("startDate") Date startDate,
                                                  @Param("endDate") Date endDate);

}
