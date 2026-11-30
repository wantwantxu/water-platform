package com.bixww.sl.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.business.abac.annotation.DataScope;
import com.bixww.sl.model.StStbprpB;
import com.bixww.sl.query.StationQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface StStbprpBDao extends BaseMapper<StStbprpB> {
    /**
     * 根据站码或站名关键字模糊搜索测站
     * @param keyword 关键字，可匹配站码或站名
     */
    @DataScope
    List<StStbprpB> listByKeyword(@Param("keyword") String keyword);

    /** 新增测站 */
    int insert(StStbprpB record);

    /** 批量新增测站 */
    int insertBatch(List<StStbprpB> list);

    @DataScope
    StStbprpB selectByStcd(@Param("stcd") String stcd);

    /** 根据站码删除测站 */
    int deleteByStcd(String stcd);

    /** 更新测站信息 */
    int update(StStbprpB record);

    /** 查询所有测站 */
    @DataScope
    List<StStbprpB> listAll();

    @DataScope
    List<StStbprpB> list(StationQuery query);
}
