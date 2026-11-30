package com.bixww.ss.convert;
import com.bixww.ss.dto.SsPaStcdManageDto;
import com.bixww.ss.model.SsPaStcdManage;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import java.util.List;

@Mapper
public interface SsPaStcdManageConver {

    SsPaStcdManageConver INSTANCE = Mappers.getMapper(SsPaStcdManageConver.class);

    List<SsPaStcdManageDto> convertDTO(List<SsPaStcdManage> list);
}
