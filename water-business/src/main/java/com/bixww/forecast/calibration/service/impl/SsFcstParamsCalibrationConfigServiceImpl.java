package com.bixww.forecast.calibration.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bixww.forecast.calibration.dto.ParameterDTO;
import com.bixww.forecast.calibration.dto.ParamsCalibrationConfigDTO;
import com.bixww.forecast.calibration.mapper.SsFcstParamsCalibrationConfigMapper;
import com.bixww.forecast.calibration.model.SsFcstParamsCalibrationConfig;
import com.bixww.forecast.calibration.model.SsFcstParamsCalibrationDetail;
import com.bixww.forecast.calibration.service.SsFcstParamsCalibrationConfigService;
import com.bixww.forecast.calibration.service.SsFcstParamsCalibrationDetailService;
import com.bixww.xcommon.util.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SsFcstParamsCalibrationConfigServiceImpl
        extends ServiceImpl<SsFcstParamsCalibrationConfigMapper, SsFcstParamsCalibrationConfig>
        implements SsFcstParamsCalibrationConfigService {

    @Autowired
    private SsFcstParamsCalibrationDetailService ssFcstParamsCalibrationDetailService;

    @Override
    @Transactional
    public boolean save(ParamsCalibrationConfigDTO dto) {
        boolean result = false;
        SsFcstParamsCalibrationConfig entity = new SsFcstParamsCalibrationConfig();
        entity.setSchemeName(dto.getSchemeName());
        entity.setModelId(dto.getModelId());
        entity.setObjectsId(dto.getObjectsId());
        entity.setFcstplanId(dto.getFcstplanId());
        entity.setStatus("pending");
        entity.setStartTime(DateUtils.formatDateTime(DateUtils.parse(dto.getStartTime())));
        entity.setEndTime(DateUtils.formatDateTime(DateUtils.parse(dto.getEndTime())));

        result = super.save(entity);

        List<ParameterDTO> parameterList = dto.getParamConfig();
        for(ParameterDTO parameter : parameterList) {
            SsFcstParamsCalibrationDetail ssFcstParamsCalibrationDetail = new SsFcstParamsCalibrationDetail();
            ssFcstParamsCalibrationDetail.setCalibrationId(entity.getId());
            ssFcstParamsCalibrationDetail.setParamName(parameter.getParamName());
            ssFcstParamsCalibrationDetail.setValueMin(parameter.getValueMin());
            ssFcstParamsCalibrationDetail.setValueMax(parameter.getValueMax());
            ssFcstParamsCalibrationDetail.setCreateTime(DateUtils.now());
            result = ssFcstParamsCalibrationDetailService.save(ssFcstParamsCalibrationDetail);
        }

        return result;
    }

    @Override
    @Transactional
    public boolean update(ParamsCalibrationConfigDTO dto) {
        boolean result = false;
        Integer id = dto.getId();
        if(id != null) {
            SsFcstParamsCalibrationConfig entity = super.getById(id);
            if(entity != null) {
                entity.setSchemeName(dto.getSchemeName());
                entity.setModelId(dto.getModelId());
                entity.setObjectsId(dto.getObjectsId());
                entity.setFcstplanId(dto.getFcstplanId());
                entity.setStatus("pending");
                entity.setStartTime(DateUtils.formatDateTime(DateUtils.parse(dto.getStartTime())));
                entity.setEndTime(DateUtils.formatDateTime(DateUtils.parse(dto.getEndTime())));
                super.updateById(entity);
            }
            result = ssFcstParamsCalibrationDetailService.deleteByCalibrationId(id);
            List<ParameterDTO> parameterList = dto.getParamConfig();
            for(ParameterDTO parameter : parameterList) {
                SsFcstParamsCalibrationDetail ssFcstParamsCalibrationDetail = new SsFcstParamsCalibrationDetail();
                ssFcstParamsCalibrationDetail.setCalibrationId(entity.getId());
                ssFcstParamsCalibrationDetail.setParamName(parameter.getParamName());
                ssFcstParamsCalibrationDetail.setValueMin(parameter.getValueMin());
                ssFcstParamsCalibrationDetail.setValueMax(parameter.getValueMax());
                ssFcstParamsCalibrationDetail.setSort(parameter.getSort());
                ssFcstParamsCalibrationDetail.setCreateTime(DateUtils.now());
                result = ssFcstParamsCalibrationDetailService.save(ssFcstParamsCalibrationDetail);
            }
        }
        return result;
    }

    @Override
    public List<ParamsCalibrationConfigDTO> listAll() {
        return this.list().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public ParamsCalibrationConfigDTO convertToDTO(SsFcstParamsCalibrationConfig entity) {
        ParamsCalibrationConfigDTO dto = new ParamsCalibrationConfigDTO();
        dto.setId(entity.getId());
        dto.setSchemeName(entity.getSchemeName());
        dto.setModelId(entity.getModelId());
        dto.setObjectsId(entity.getObjectsId());
        dto.setFcstplanId(entity.getFcstplanId());
        dto.setStartTime(DateUtils.formatDateTime(DateUtils.parse(entity.getStartTime())));
        dto.setEndTime(DateUtils.formatDateTime(DateUtils.parse(entity.getEndTime())));
        return dto;
    }
}
