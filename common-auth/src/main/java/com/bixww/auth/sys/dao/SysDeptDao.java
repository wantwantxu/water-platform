package com.bixww.auth.sys.dao;


import com.bixww.auth.sys.model.SysDept;
import com.bixww.auth.sys.query.SysDeptQuery;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * @description 部门Dao
 * @author water-platform
 * @date 2020-04-20 11:49:08
 */
public interface SysDeptDao{
    /**
     * 查询
     */
    List<SysDept> getList(@Param("queryParam") SysDeptQuery queryParam);


    /**
     * 批量创建
     */
    int insertList(@Param("list") List<SysDept> sysDeptList);
}
