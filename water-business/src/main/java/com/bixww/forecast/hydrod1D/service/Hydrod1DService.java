package com.bixww.forecast.hydrod1D.service;

import com.bixww.forecast.hydrod1D.dto.Hydrod1DParamDTO;

/**
 * 一维水动力模型计算服务实现类
 */
public interface Hydrod1DService {

    /**
     * 根据模型参数与降雨数据计算预报流量、水位
     *
     * @param paramDTO 一维水动力模型输入参数
     * @param startTime 模拟起始时间
     * @param endTime   模拟结束时间
     */
    public void simulate(Hydrod1DParamDTO paramDTO,
                         String startTime,
                         String endTime);
}
