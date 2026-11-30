package com.bixww.ss.convert;

import com.bixww.ss.dto.SsSparePartsInfoDto;
import com.bixww.ss.model.SsSparePartsInfo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import java.util.List;

@Mapper
public interface SsSparePartsInfoConvert {

    SsSparePartsInfoConvert INSTANCE = Mappers.getMapper(SsSparePartsInfoConvert.class);

    SsSparePartsInfoDto convert(SsSparePartsInfo bean);

    SsSparePartsInfo convert(SsSparePartsInfoDto bean);

    List<SsSparePartsInfoDto> convert(List<SsSparePartsInfo> list);
}
