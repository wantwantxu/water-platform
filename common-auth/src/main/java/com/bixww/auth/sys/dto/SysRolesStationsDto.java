package com.bixww.auth.sys.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SysRolesStationsDto {

    private String id;
    private String name;
    private String roleId;
    private String stcd;
    private String sttp;
    private String stnm;

}
