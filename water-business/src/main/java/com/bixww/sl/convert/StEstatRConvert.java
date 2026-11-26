package com.bixww.sl.convert;
import com.bixww.sl.dto.StEstatRDto;
import com.bixww.sl.model.StEstatR;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface StEstatRConvert {

    StEstatRConvert INSTANCE = Mappers.getMapper(StEstatRConvert.class);

    StEstatRDto convert(StEstatR bean);

    StEstatR convert(StEstatRDto bean);

    List<StEstatRDto> convert(List<StEstatR> list);

}
