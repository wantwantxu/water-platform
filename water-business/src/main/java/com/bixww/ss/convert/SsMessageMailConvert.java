package com.bixww.ss.convert;

import com.bixww.ss.dto.SsMessageMailDto;
import com.bixww.ss.model.SsMessageMail;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface SsMessageMailConvert {

    SsMessageMailConvert INSTANCE = Mappers.getMapper(SsMessageMailConvert.class);

    SsMessageMailDto convert(SsMessageMail bean);

    SsMessageMail convert(SsMessageMailDto bean);

    List<SsMessageMailDto> convert(List<SsMessageMail> list);
}
