package com.bixww.ss.convert;

import com.bixww.ss.dto.SsStcdKDto;
import com.bixww.ss.model.SsStationK;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface SsStcdKConver {


    SsStcdKConver INSTANCE = Mappers.getMapper(SsStcdKConver.class);

    List<SsStcdKDto> convertDTO(List<SsStationK> list);
}
