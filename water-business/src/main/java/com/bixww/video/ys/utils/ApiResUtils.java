package com.bixww.video.ys.utils;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;

public class ApiResUtils {

    public static String getCode(String apiRes){
        JSONObject jsonObject = JSONUtil.parseObj(apiRes);
        Object codeObj = jsonObject.get("code");
        return null != codeObj ? codeObj.toString() : null;
    }

    public static String getData(String apiRes){
        JSONObject jsonObject = JSONUtil.parseObj(apiRes);
        Object dataObj = jsonObject.get("data");
        return null != dataObj ? dataObj.toString() : null;
    }
}
