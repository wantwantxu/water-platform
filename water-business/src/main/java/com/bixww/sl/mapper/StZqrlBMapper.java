package com.bixww.sl.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.sl.model.StZqrlB;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import com.bixww.xcommon.util.StringUtils;

import java.util.Date;
import java.util.List;


/**
 * (StZqrlB)表数据库访问层
 *
 * @author makejava
 * @since 2022-12-28 11:31:11
 */
public interface StZqrlBMapper extends BaseMapper<StZqrlB> {

    default List<StZqrlB> list(String stcd){
        QueryWrapperX queryWrapperX = new QueryWrapperX<StZqrlB>();
        if (StringUtils.isNotBlank(stcd)) {
            queryWrapperX.eqIfPresent("stcd", stcd);
        }
        return selectList(queryWrapperX);
    }

    /**
     * 按复合键定位单条点据：stcd + lnnm + bgtm + ptno（空字段按 IS NULL 匹配）
     */
    default StZqrlB findByKey(String stcd, String lnnm, Date bgtm, java.math.BigDecimal ptno) {
        QueryWrapperX<StZqrlB> w = new QueryWrapperX<>();
        w.eq("stcd", stcd);
        applyKey(w, lnnm, bgtm, ptno);
        List<StZqrlB> list = selectList(w.last("LIMIT 1"));
        return (list == null || list.isEmpty()) ? null : list.get(0);
    }

    /**
     * 按复合键删除单条点据
     */
    default int deleteByKey(String stcd, String lnnm, Date bgtm, java.math.BigDecimal ptno) {
        QueryWrapperX<StZqrlB> w = new QueryWrapperX<>();
        w.eq("stcd", stcd);
        applyKey(w, lnnm, bgtm, ptno);
        return delete(w);
    }

    /**
     * 删除站点全部曲线点据（删站级联用）
     */
    default int deleteByStcd(String stcd) {
        QueryWrapperX<StZqrlB> w = new QueryWrapperX<>();
        w.eq("stcd", stcd);
        return delete(w);
    }

    /**
     * 删除整条曲线（stcd + lnnm + bgtm，空字段按 IS NULL 匹配），返回删除点数
     */
    default int deleteCurve(String stcd, String lnnm, Date bgtm) {
        QueryWrapperX<StZqrlB> w = new QueryWrapperX<>();
        w.eq("stcd", stcd);
        if (StringUtils.isBlank(lnnm)) {
            w.isNull("lnnm");
        } else {
            w.eq("lnnm", lnnm);
        }
        if (bgtm == null) {
            w.isNull("bgtm");
        } else {
            w.eq("bgtm", bgtm);
        }
        return delete(w);
    }

    default void applyKey(QueryWrapperX<StZqrlB> w, String lnnm, Date bgtm, java.math.BigDecimal ptno) {
        if (StringUtils.isBlank(lnnm)) {
            w.isNull("lnnm");
        } else {
            w.eq("lnnm", lnnm);
        }
        if (bgtm == null) {
            w.isNull("bgtm");
        } else {
            w.eq("bgtm", bgtm);
        }
        if (ptno == null) {
            w.isNull("ptno");
        } else {
            // ptno 列为 numeric：String 参数需显式 CAST（PG 的比较运算无 numeric=varchar 隐式转换）
            w.apply("ptno = CAST({0} AS numeric)", ptno);
        }
    }
}

