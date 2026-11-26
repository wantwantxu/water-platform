package com.bixww.sl.convert;
import com.bixww.sl.dto.StDayevRDto;
import com.bixww.sl.model.StDayevR;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;
@Mapper
public interface StDayevRConvert {

    StDayevRConvert INSTANCE = Mappers.getMapper(StDayevRConvert.class);

    StDayevRDto convert(StDayevR bean);

    StDayevR convert(StDayevRDto bean);

    List<StDayevRDto> convert(List<StDayevR> list);
}
