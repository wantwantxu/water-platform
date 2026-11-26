package com.bixww.ss.dto;

import lombok.Data;

import java.util.List;

@Data
public class SsMessagePersonDto {

    private Integer id;
    private String name;
    private String sex;
    private String unit;
    private String department;
    private String duty;
    private String phone;
    private String regionName;
    private String tagIds;

    private List<Integer> ids;
}
