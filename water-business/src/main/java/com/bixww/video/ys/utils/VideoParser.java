package com.bixww.video.ys.utils;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.bixww.video.ss.model.SsVideo;

import java.util.List;

public class VideoParser {
    public static List<SsVideo> parseFromJsonObject(JSONObject jsonObject) {
        // 提取 list 数组
        JSONArray list = jsonObject.getJSONArray("list");

        // 转成 List<SsVideo>
        return JSONUtil.toList(list, SsVideo.class);
    }
}
