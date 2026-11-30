package com.bixww.ss.convert;
import com.bixww.forecast.pa.dto.SsPaDto;
import com.bixww.ss.model.SsPa;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface SsPaConver {//SsPaStcdManageConver
    SsPaConver INSTANCE = Mappers.getMapper(SsPaConver.class);

    List<SsPaDto> convertDTO(List<SsPa> list);//SsStcdKConver
}
