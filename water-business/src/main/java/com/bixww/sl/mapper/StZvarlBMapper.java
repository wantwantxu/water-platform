package com.bixww.sl.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.sl.model.StZvarlB;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * (StZvarlB)表数据库访问层
 *
 * @since 2022-12-28 14:26:26
 */
public interface StZvarlBMapper extends BaseMapper<StZvarlB> {

    default List<StZvarlB> list(String stcd){
        LambdaQueryWrapper<StZvarlB> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(StZvarlB::getStcd, stcd);
        queryWrapper.orderByAsc(StZvarlB::getRz);
        return selectList(queryWrapper);
    }

    /**
     * 按复合键定位单条点据：stcd + mstm + ptno（空字段按 IS NULL 匹配）
     */
    default StZvarlB findByKey(String stcd, Date mstm, BigDecimal ptno) {
        QueryWrapper<StZvarlB> w = new QueryWrapper<>();
        w.eq("stcd", stcd);
        if (mstm == null) {
            w.isNull("mstm");
        } else {
            w.eq("mstm", mstm);
        }
        if (ptno == null) {
            w.isNull("ptno");
        } else {
            w.eq("ptno", ptno);
        }
        List<StZvarlB> list = selectList(w.last("LIMIT 1"));
        return (list == null || list.isEmpty()) ? null : list.get(0);
    }

    /**
     * 按复合键删除单条点据
     */
    default int deleteByKey(String stcd, Date mstm, BigDecimal ptno) {
        QueryWrapper<StZvarlB> w = new QueryWrapper<>();
        w.eq("stcd", stcd);
        if (mstm == null) {
            w.isNull("mstm");
        } else {
            w.eq("mstm", mstm);
        }
        if (ptno == null) {
            w.isNull("ptno");
        } else {
            w.eq("ptno", ptno);
        }
        return delete(w);
    }

    /**
     * 删除站点全部曲线点据（删站级联用）
     */
    default int deleteByStcd(String stcd) {
        QueryWrapper<StZvarlB> w = new QueryWrapper<>();
        w.eq("stcd", stcd);
        return delete(w);
    }

    /**
     * 删除整条曲线（stcd + mstm，空字段按 IS NULL 匹配），返回删除点数
     */
    default int deleteCurve(String stcd, Date mstm) {
        QueryWrapper<StZvarlB> w = new QueryWrapper<>();
        w.eq("stcd", stcd);
        if (mstm == null) {
            w.isNull("mstm");
        } else {
            w.eq("mstm", mstm);
        }
        return delete(w);
    }
}

