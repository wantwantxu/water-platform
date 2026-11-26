package com.bixww.sl.convert;

import com.bixww.sl.dto.StRsvrRDto;
import com.bixww.sl.model.StRsvrR;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface StRsvrRConvert {

    StRsvrRConvert INSTANCE = Mappers.getMapper(StRsvrRConvert.class);

    StRsvrRDto convert(StRsvrR bean);

    StRsvrR convert(StRsvrRDto bean);

    List<StRsvrRDto> convert(List<StRsvrR> list);
}
