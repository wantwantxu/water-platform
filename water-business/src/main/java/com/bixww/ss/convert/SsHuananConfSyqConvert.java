package com.bixww.ss.convert;
import com.bixww.ss.dto.SsHuananConfSyqDto;
import com.bixww.ss.model.SsHuananConfSyq;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import java.util.List;

@Mapper
public interface SsHuananConfSyqConvert {

    SsHuananConfSyqConvert INSTANCE = Mappers.getMapper(SsHuananConfSyqConvert.class);


    List<SsHuananConfSyqDto> convert(List<SsHuananConfSyq> bean);
}
