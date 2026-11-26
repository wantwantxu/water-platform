package com.bixww.video.hik.service;

import cn.hutool.json.JSONObject;
import com.bixww.video.hik.query.ResourcesByParamsQuery;

public interface ResourceService {

    public JSONObject listPage(ResourcesByParamsQuery query) throws Exception;
    public JSONObject listCameras(ResourcesByParamsQuery query) throws Exception;
}
