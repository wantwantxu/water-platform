package com.bixww.ss.convert;

import com.bixww.ss.dto.SsDangerAreaInfoControllerDto;
import com.bixww.ss.model.SsDangerAreaInfo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface SsDangerAreaInfoControllerDtoConvert {

    SsDangerAreaInfoControllerDtoConvert INSTANCE = Mappers.getMapper(SsDangerAreaInfoControllerDtoConvert.class);

    SsDangerAreaInfo convert(SsDangerAreaInfoControllerDto bean);

    SsDangerAreaInfoControllerDto convert(SsDangerAreaInfo bean);

    List<SsDangerAreaInfo> convert(List<SsDangerAreaInfoControllerDto> list);
}
