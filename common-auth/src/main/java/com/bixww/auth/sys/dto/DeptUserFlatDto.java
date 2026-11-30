package com.bixww.auth.sys.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class DeptUserFlatDto implements Serializable {

    /** 部门 */
    private String deptId;
    private String deptName;
    private String deptPid;

    /** 用户（可能为空） */
    private String userId;
    private String username;
}
