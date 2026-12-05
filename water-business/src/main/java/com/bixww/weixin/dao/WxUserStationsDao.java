package com.bixww.weixin.dao;

import com.bixww.weixin.dto.WxUserStationsDto;
import com.bixww.weixin.query.WxUserStationsQuery;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

public interface WxUserStationsDao {
    List<WxUserStationsDto> listStation(@Param("query") WxUserStationsQuery query);
    List<WxUserStationsDto> listDiffStation(@Param("query") WxUserStationsQuery query);

    /** 批量新增用户订阅，依赖 (user_id, stcd) 唯一索引实现幂等。 */
    int insertBatch(@Param("userId") String userId,
                    @Param("stcds") Collection<String> stcds,
                    @Param("status") String status);

    /** 批量删除用户订阅。 */
    int deleteByStcds(@Param("userId") String userId, @Param("stcds") Collection<String> stcds);

    /** 批量审批用户订阅。 */
    int approveByStcds(@Param("stcds") Collection<String> stcds, @Param("status") String status);
}
