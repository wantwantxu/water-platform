package com.bixww.ss.convert;
import com.bixww.ss.dto.SsPaProjectManageDto;
import com.bixww.ss.model.SsPaProjectManage;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import java.util.List;

@Mapper
public interface SsPaProjectManageConver {

    SsPaProjectManageConver INSTANCE = Mappers.getMapper(SsPaProjectManageConver.class);

    List<SsPaProjectManageDto> convertDTO(List<SsPaProjectManage> list);
}
