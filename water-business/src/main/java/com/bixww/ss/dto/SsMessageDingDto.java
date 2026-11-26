package com.bixww.ss.dto;

import lombok.Data;

@Data
public class SsMessageDingDto {

    private Integer id;
    private String name;
    private String webhook;
    private String secret;
}
