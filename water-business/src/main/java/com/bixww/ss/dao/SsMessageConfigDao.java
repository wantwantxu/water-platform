package com.bixww.ss.dao;

import com.bixww.business.abac.annotation.DataScope;
import com.bixww.ss.dto.SsMessageConfigDto;
import com.bixww.ss.model.SsMessageConfig;
import com.bixww.ss.query.SsMessageQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SsMessageConfigDao {

    @DataScope(stationField = "stcd", tableAlias = "c")
    List<SsMessageConfigDto> list(@Param("queryParam") SsMessageQuery query);

    Integer insertAll(@Param("queryParam") List<SsMessageConfig> list);

    @DataScope(stationField = "stcd")
    Integer count(@Param("queryParam") SsMessageConfigDto ssMessageConfigDto);

    /**
     * 功能描述: 根据名称和手机号进行查询,返回数量
     * @Author: 王辉
     * @Date: 2024/5/15 16:15
     **/
    @DataScope(stationField = "stcd")
    Integer selectReceiptPerson(@Param("queryParam") SsMessageConfigDto ssMessageConfigDto);

    /**
     * 功能描述: 根据名称进行模糊查询
     * @Author: 王辉
     * @Date: 2024/5/15 16:15
     **/
    @DataScope(stationField = "stcd")
    List<SsMessageConfigDto> selectNameList(@Param("queryParam") SsMessageConfigDto ssMessageConfigDto);


    Integer updateBatch(List<SsMessageConfigDto> beans);
}
