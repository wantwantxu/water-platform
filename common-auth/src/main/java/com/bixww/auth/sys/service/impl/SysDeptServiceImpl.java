package com.bixww.auth.sys.service.impl;

import com.bixww.auth.sys.convert.SysDeptConvert;
import com.bixww.auth.sys.dao.SysDeptDao;
import com.bixww.auth.sys.dto.SysDeptDto;
import com.bixww.auth.sys.mapper.SysDeptMapper;
import com.bixww.auth.sys.query.SysDeptQuery;
import com.bixww.auth.sys.service.SysDeptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @author water-platform
 * @description 部门ServiceImpl
 * @date 2020-04-20 11:49:08
 */
@Service
public class SysDeptServiceImpl implements SysDeptService {
    @Autowired
    private SysDeptMapper sysDeptMapper;
    @Autowired
    private SysDeptDao sysDeptDao;

    /**
     * 分页查询
     */
    @Override
    public List<SysDeptDto> list(SysDeptQuery query) {
        return SysDeptConvert.INSTANCE.convert(sysDeptMapper.list(query));
    }

    /**
     * 创建
     */
    @Override
    public int insertSysDept(SysDeptDto sysDeptDTO) {
        return sysDeptMapper.insert(SysDeptConvert.INSTANCE.convert(sysDeptDTO));
    }

    @Override
    public List<SysDeptDto> listChildrensByPid(String pid) {
        SysDeptQuery query = new SysDeptQuery();
        query.setPid(pid);
        return list(query);
    }

    /**
     * 删除
     */
    @Override
    public int delete(SysDeptQuery query) {
        return sysDeptMapper.deleteById(query.getId());
    }

    /**
     *删除多项
     */
    @Override
    public int deleteMultiple(ArrayList<String> deptList) {
        int result = sysDeptMapper.deleteMultiple(deptList);
        return result;
    }


    /**
     * 修改
     */
    @Override
    public int update(SysDeptDto sysDeptDTO) {
        return sysDeptMapper.updateById(SysDeptConvert.INSTANCE.convert(sysDeptDTO));
    }


}
