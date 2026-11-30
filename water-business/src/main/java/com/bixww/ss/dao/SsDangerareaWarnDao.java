package com.bixww.ss.dao;

import com.bixww.ss.model.SsDangerareaWarn;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SsDangerareaWarnDao {


    int insertBatch(@Param("list") List<SsDangerareaWarn> list);

    Integer deleteByIdDangerareaId(Integer dangerareaId);

    void updateData(SsDangerareaWarn ssDangerareaWarn);
}
