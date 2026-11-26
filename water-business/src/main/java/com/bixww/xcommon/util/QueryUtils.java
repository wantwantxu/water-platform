package com.bixww.xcommon.util;

public class QueryUtils {

    public static Boolean isAsc(String sortOrder){
        if(StringUtils.equalsAny(sortOrder,"asc","ascend")){
            return true;
        }
        return false;
    }

    public static Boolean isDesc(String sortOrder){
        if(StringUtils.equalsAny(sortOrder,"desc","descend")){
            return true;
        }
        return false;
    }
}
