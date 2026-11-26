package com.bixww.ss.convert;

import com.bixww.ss.dto.SsDangerAreaInfoDto;
import com.bixww.ss.model.SsDangerAreaInfo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface SsDangerAreaConvert {

    SsDangerAreaConvert INSTANCE = Mappers.getMapper(SsDangerAreaConvert.class);

    SsDangerAreaInfoDto convert(SsDangerAreaInfo bean);

    SsDangerAreaInfo convert(SsDangerAreaInfoDto bean);

    List<SsDangerAreaInfoDto> convert(List<SsDangerAreaInfo> list);
}
