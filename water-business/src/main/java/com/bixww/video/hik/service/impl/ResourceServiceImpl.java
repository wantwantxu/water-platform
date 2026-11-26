package com.bixww.video.hik.service.impl;

import cn.hutool.json.JSONObject;
import com.bixww.video.hik.config.Api;
import com.bixww.video.hik.query.ResourcesByParamsQuery;
import com.bixww.video.hik.service.ResourceService;
import com.bixww.video.hik.utils.HttpUtils;
import com.bixww.video.hik.utils.RespUtils;
import com.bixww.xcommon.util.ArrayUtils;
import org.springframework.stereotype.Service;

@Service
public class ResourceServiceImpl implements ResourceService {

    @Override
    public JSONObject listPage(ResourcesByParamsQuery query) throws Exception {

        JSONObject jsonBody = new JSONObject();
        jsonBody.set("regionIndexCodes", ArrayUtils.join(query.getRegionIndexCodes(),","));
        jsonBody.set("resourceType", "camera");
        jsonBody.set("pageNo", query.getPageNo());
        jsonBody.set("pageSize", query.getPageSize());
        String result = HttpUtils.post(Api.RESOURCE_RESOURCESBYPARAMS, jsonBody);

        return RespUtils.getData(result);
    }

    @Override
    public JSONObject listCameras(ResourcesByParamsQuery query) throws Exception {
        JSONObject jsonObject = new JSONObject();
        jsonObject.set("pageNo",query.getPageNo());
        jsonObject.set("pageSize",query.getPageSize());
        String result = HttpUtils.post(Api.RESOURCE_REGIONINDEXCODE_V1, jsonObject);
        return RespUtils.getData(result);
    }
}
