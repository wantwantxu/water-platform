package com.bixww.ss.convert;
import com.bixww.ss.dto.SsHuananConfVideoDto;
import com.bixww.ss.model.SsHuananConfVideo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import java.util.List;

@Mapper
public interface SsHuananConfVideoConvert {

    SsHuananConfVideoConvert INSTANCE = Mappers.getMapper(SsHuananConfVideoConvert.class);

    List<SsHuananConfVideoDto> convert(List<SsHuananConfVideo> bean);
}
