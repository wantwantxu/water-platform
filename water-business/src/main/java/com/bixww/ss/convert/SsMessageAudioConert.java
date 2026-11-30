package com.bixww.ss.convert;

import com.bixww.ss.dto.SsMessageAudioDto;
import com.bixww.ss.model.SsMessageAudio;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface SsMessageAudioConert {

    SsMessageAudioConert INSTANCE = Mappers.getMapper(SsMessageAudioConert.class);

    SsMessageAudioDto convert(SsMessageAudio bean);

    SsMessageAudio convert(SsMessageAudioDto bean);

    List<SsMessageAudioDto> convert(List<SsMessageAudio> list);
}
