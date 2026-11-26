package com.bixww.ss.convert;

import com.bixww.ss.dto.SsRuleActDto;
import com.bixww.ss.model.SsRuleAct;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface SsRuleActConvert {

    SsRuleActConvert INSTANCE = Mappers.getMapper(SsRuleActConvert.class);

    SsRuleActDto convert(SsRuleAct bean);

    SsRuleAct convert(SsRuleActDto bean);

    List<SsRuleActDto> convertDTO(List<SsRuleAct> list);

    List<SsRuleAct> convertVO(List<SsRuleActDto> list);
}
