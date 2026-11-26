package com.bixww.sl.dto;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.List;

@ApiModel(value = "库容关系导入返回的数据")
@Data
public class StzValBImportDto {

    private List<StZvarlBDto> stZvarlBDtoList;
    private Integer successCount;
    private List<Integer> failIndex;
    private List<Integer> errorIndex;
    private Integer failCount;

}
