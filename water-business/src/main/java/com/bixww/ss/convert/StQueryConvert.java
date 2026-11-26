package com.bixww.ss.convert;

import com.bixww.ss.dto.SsDangerAreaInfoDto;
import com.bixww.ss.query.StQuery;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface StQueryConvert {

    StQueryConvert INSTANCE = Mappers.getMapper(StQueryConvert.class);

    SsDangerAreaInfoDto convert(StQuery bean);

    StQuery convert(SsDangerAreaInfoDto bean);

    List<SsDangerAreaInfoDto> convert(List<StQuery> list);
}
