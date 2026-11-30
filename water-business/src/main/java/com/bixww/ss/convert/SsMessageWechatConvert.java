package com.bixww.ss.convert;

import com.bixww.ss.dto.SsMessageWechatDto;
import com.bixww.ss.model.SsMessageWechat;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface SsMessageWechatConvert {

    SsMessageWechatConvert INSTANCE = Mappers.getMapper(SsMessageWechatConvert.class);

    SsMessageWechatDto convert(SsMessageWechat bean);

    SsMessageWechat convert(SsMessageWechatDto bean);

    List<SsMessageWechatDto> convert(List<SsMessageWechat> list);
}
