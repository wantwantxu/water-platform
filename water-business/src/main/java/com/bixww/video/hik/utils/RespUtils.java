package com.bixww.video.hik.utils;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.bixww.video.hik.config.Api;
import com.bixww.xcommon.util.StringUtils;

public class RespUtils {

    public static JSONObject getData(String resp) throws Exception {
        JSONObject jsonObject = JSONUtil.parseObj(resp);
        if (null != jsonObject) {
            String code = jsonObject.getStr("code");
            String msg = jsonObject.getStr("msg");
            JSONObject data = jsonObject.getJSONObject("data");

            if (StringUtils.equals(code, Api.CODE_SUCCESS)) {
                return data;
            } else {
                throw new Exception(msg);
            }
        }
        throw new Exception(resp);
    }
}
