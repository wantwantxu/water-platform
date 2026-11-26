package com.bixww.sl.convert;

import com.bixww.sl.dto.StStbprpBDetailDto;
import com.bixww.sl.dto.StStbprpBDto;
import com.bixww.sl.model.StStbprpB;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface StStbprpBConvert {

    StStbprpBConvert INSTANCE = Mappers.getMapper(StStbprpBConvert.class);

    StStbprpBDto convert(StStbprpB bean);
    StStbprpBDetailDto convertDetail(StStbprpB bean);

    StStbprpB convert(StStbprpBDto bean);

    List<StStbprpBDto> convert(List<StStbprpB> list);
}
