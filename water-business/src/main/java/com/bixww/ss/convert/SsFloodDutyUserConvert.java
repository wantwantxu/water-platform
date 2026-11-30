package com.bixww.ss.convert;

import com.bixww.ss.dto.SsFloodDutyUserDto;
import com.bixww.ss.model.SsFloodDutyUser;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author xy
 * @date 2024/5/27 上午10:42
 */
@Mapper
public interface SsFloodDutyUserConvert {
    SsFloodDutyUserConvert INSTANCE = Mappers.getMapper(SsFloodDutyUserConvert.class);

    SsFloodDutyUserDto convert(SsFloodDutyUser ssFloodDutyUser);
    List<SsFloodDutyUserDto> convert(List<SsFloodDutyUser> list);
}
