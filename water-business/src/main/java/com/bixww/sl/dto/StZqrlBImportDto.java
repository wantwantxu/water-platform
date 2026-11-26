package com.bixww.sl.dto;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.List;

@ApiModel(value = "水位流量关系导入返回的数据")
@Data
public class StZqrlBImportDto {
    private List<StZqrlBDto> stZqrlBDtoList;
    private Integer successCount;
    private List<Integer> failIndex;
    private List<Integer> errorIndex;
    private Integer failCount;
}
