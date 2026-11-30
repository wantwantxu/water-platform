package com.bixww.ss.convert;

import com.bixww.ss.dto.SsMessageHistoryDto;
import com.bixww.ss.model.SsMessageHistory;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface SsMessageHistoryConvert {

    SsMessageHistoryConvert INSTANCE = Mappers.getMapper(SsMessageHistoryConvert.class);

    SsMessageHistoryDto convert(SsMessageHistory bean);

    SsMessageHistory convert(SsMessageHistoryDto bean);

    List<SsMessageHistoryDto> convert(List<SsMessageHistory> list);
}
