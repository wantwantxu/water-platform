package com.bixww.threshold.dao;


import com.bixww.threshold.dto.ConfigWarnDTO;
import com.bixww.duty.query.ConfigWarnQuery;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SsConfigWarnDao {
    /**
     * 查询
     */
    List<ConfigWarnDTO> listRelNotify(
            @Param("warnTypeList") List<String> warnTypeList,
            @Param("query") ConfigWarnQuery query);
}
