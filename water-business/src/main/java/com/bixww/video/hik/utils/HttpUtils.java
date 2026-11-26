package com.bixww.video.hik.utils;

import cn.hutool.json.JSONObject;
import com.bixww.video.hik.config.Api;
import com.hikvision.artemis.sdk.ArtemisHttpUtil;
import com.hikvision.artemis.sdk.config.ArtemisConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public class HttpUtils {
    private static final Logger logger = LoggerFactory.getLogger(HttpUtils.class);

    public static String post(String url, JSONObject jsonBody){
        String schema = "https://";
        String host = ArtemisConfig.host == null ? "" : ArtemisConfig.host.trim();
        if (host.startsWith("http://")) {
            schema = "http://";
            host = host.substring("http://".length());
        } else if (host.startsWith("https://")) {
            schema = "https://";
            host = host.substring("https://".length());
        }
        while (host.endsWith("/")) {
            host = host.substring(0, host.length() - 1);
        }
        ArtemisConfig.host = host;

        String requestPath = url.startsWith("/") ? url : "/" + url;
        String contentType = "application/json";
        Map<String, String> path = new HashMap<>(2);
        path.put(schema, requestPath);
        String body = jsonBody.toJSONString(0);
        logger.info("海康接口请求地址: {}{}{}", schema, host, requestPath);
        String result = ArtemisHttpUtil.doPostStringArtemis(path, body, null, null, contentType , null);
        return result;
    }
}
