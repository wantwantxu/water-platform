package com.bixww.forecast.objects.service;


import com.bixww.forecast.objects.model.SsFcstModelParams;

import java.util.List;

public interface SsFcstModelParamsService {

    /**
     * 获取所有
     */
    List<SsFcstModelParams> list(Integer modelId);

    /**
     * 新增模型参数
     */
    int save(SsFcstModelParams ssFcstModelParams);

    /**
     * 修改模型参数
     */
    int update(SsFcstModelParams ssFcstModelParams);

    /**
     * 删除模型参数
     */
    int remove(Integer id);
}
