package com.bixww.sys.convert;

import com.bixww.sys.dto.SysDeptDto;
import com.bixww.sys.model.SysDept;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface SysDeptConvert {

    SysDeptConvert INSTANCE = Mappers.getMapper(SysDeptConvert.class);

    SysDeptDto convert(SysDept bean);

    SysDept convert(SysDeptDto bean);

    List<SysDeptDto> convert(List<SysDept> list);

    List<SysDept> convertVO(List<SysDeptDto> list);

}
