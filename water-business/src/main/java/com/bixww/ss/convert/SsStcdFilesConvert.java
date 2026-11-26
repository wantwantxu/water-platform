package com.bixww.ss.convert;

import com.bixww.ss.dto.SsStcdFilesDto;
import com.bixww.ss.model.SsStcdFiles;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface SsStcdFilesConvert {

    SsStcdFilesConvert INSTANCE = Mappers.getMapper(SsStcdFilesConvert.class);

    SsStcdFilesDto convert(SsStcdFiles bean);

    SsStcdFiles convert(SsStcdFilesDto bean);

    List<SsStcdFilesDto> convertDTO(List<SsStcdFiles> list);

    List<SsStcdFiles> convertVO(List<SsStcdFilesDto> list);
}
