package com.bixww.ss.convert;

import com.bixww.ss.dto.SsRuleTriggerDto;
import com.bixww.ss.model.SsRuleTrigger;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface SsRuleTriggerConvert {

    SsRuleTriggerConvert INSTANCE = Mappers.getMapper(SsRuleTriggerConvert.class);

    SsRuleTriggerDto convert(SsRuleTrigger bean);

    SsRuleTrigger convert(SsRuleTriggerDto bean);

    List<SsRuleTriggerDto> convertDTO(List<SsRuleTrigger> list);

    List<SsRuleTrigger> convertVO(List<SsRuleTriggerDto> list);
}
