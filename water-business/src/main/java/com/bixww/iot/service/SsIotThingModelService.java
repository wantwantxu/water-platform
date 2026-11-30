package com.bixww.iot.service;

import com.bixww.iot.dto.SsIotThingModelDTO;
import com.bixww.iot.model.SsIotThingModel;
import com.bixww.iot.query.SsIotThingModelQuery;
import com.bixww.xcommon.vo.IPage;

import java.math.BigDecimal;
import java.util.List;

/**
 * 物模型 Service。
 */
public interface SsIotThingModelService {

    /** 分页查询物模型主表 */
    IPage<SsIotThingModel> listPage(SsIotThingModelQuery query);

    /** 新增物模型主表 */
    int save(SsIotThingModelQuery query);

    /** 修改物模型主表 */
    int update(SsIotThingModelQuery query);

    /** 删除物模型（级联删除子表） */
    int delete(BigDecimal id);

    /** 批量删除物模型（级联删除子表） */
    int deleteMultiple(BigDecimal[] ids);

    /** 查询全部（不分页，供下拉等使用） */
    List<SsIotThingModel> listAll();

    /** 查询物模型详情（主表 + 属性/事件/服务） */
    SsIotThingModelDTO getDetail(BigDecimal modelId);

    /** 整体保存物模型详情（主表更新 + 子表先删后插，事务） */
    int saveDetail(SsIotThingModelDTO dto);
}
