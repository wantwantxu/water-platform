package com.bixww.ss.convert;

import com.bixww.ss.dto.SsReservoirDto;
import com.bixww.ss.model.SsReservoir;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface SsReservoirConvert {
    SsReservoirConvert INSTANCE = Mappers.getMapper(SsReservoirConvert.class);

    SsReservoirDto convert(SsReservoir bean);

    SsReservoir convert(SsReservoirDto bean);

    List<SsReservoirDto> convert(List<SsReservoir> list);
}
