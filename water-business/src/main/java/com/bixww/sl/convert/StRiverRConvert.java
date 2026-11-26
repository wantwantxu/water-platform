package com.bixww.sl.convert;

import com.bixww.sl.dto.StRiverRDto;
import com.bixww.sl.model.StRiverR;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface StRiverRConvert {

    StRiverRConvert INSTANCE = Mappers.getMapper(StRiverRConvert.class);

    StRiverRDto convert(StRiverR bean);

    StRiverR convert(StRiverRDto bean);

    List<StRiverRDto> convert(List<StRiverR> list);
}
