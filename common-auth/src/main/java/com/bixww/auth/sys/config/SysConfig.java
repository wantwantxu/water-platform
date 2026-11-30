package com.bixww.auth.sys.config;

import com.bixww.xcommon.util.StringUtils;

public interface SysConfig {
    public static final String SYSADMIN_ID = "1";

    public static boolean isSysAdmin(String id){
        if(StringUtils.equals(id, SYSADMIN_ID)){
            return true;
        }
        return false;
    }
}
