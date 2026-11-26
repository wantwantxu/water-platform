package com.bixww.sl.convert;

import com.bixww.sl.dto.StPptnRDto;
import com.bixww.sl.model.StPptnR;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface StPptnRConvert {

    StPptnRConvert INSTANCE = Mappers.getMapper(StPptnRConvert.class);

    StPptnRDto convert(StPptnR bean);

    StPptnR convert(StPptnRDto bean);

    List<StPptnRDto> convert(List<StPptnR> list);
}
