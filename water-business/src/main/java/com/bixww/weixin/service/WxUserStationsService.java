package com.bixww.weixin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bixww.weixin.dto.WxUserStationsDto;
import com.bixww.weixin.model.WxUserStations;
import com.bixww.weixin.query.WxUserStationsQuery;

import java.util.List;

public interface WxUserStationsService {
    /** 分页查询用户订阅列表 */
    Page<WxUserStations> listPage(WxUserStationsQuery query);
    /** 查询可订阅站点 */
    List<WxUserStationsDto> listAvailable(WxUserStationsQuery query);
    /** 为用户添加订阅 */
    int insert(String userId, String[] stcds);
    /** 删除用户订阅 */
    int delete(String userId, String[] stcds);
    /** 审批通过 */
    int approve(String... stcds);
    /** 批量审批通过 */
    int batchApprove(String... stcds);
}
