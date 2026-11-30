package com.bixww.video.ss.convert;


import com.bixww.video.ss.model.SsVideoStcd;
import com.bixww.video.ss.query.SsVideoQuery;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface SsVideoStcdConvert {

    SsVideoStcdConvert INSTANCE = Mappers.getMapper(SsVideoStcdConvert.class);

    SsVideoStcd convert(SsVideoQuery bean);

    SsVideoQuery convert(SsVideoStcd bean);

}
