package com.bixww.auth.sys.dao;

import com.bixww.auth.sys.model.SysDict;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * @description 系统字典表Dao
 * @author water-platform
 * @date 2020-04-23 11:54:20
 */
public interface SysDictDao{
    /**
     * 批量创建
     */
    int insertList(@Param("list") List<SysDict> sysDictList);
}
