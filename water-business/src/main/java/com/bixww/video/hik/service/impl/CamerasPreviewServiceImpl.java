package com.bixww.video.hik.service.impl;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.bixww.video.hik.config.Api;
import com.bixww.video.hik.query.CamerasPreviewQuery;
import com.bixww.video.hik.service.CamerasPreviewService;
import com.bixww.video.hik.utils.HttpUtils;
import com.bixww.video.hik.utils.RespUtils;
import com.bixww.video.ss.dao.SsVideoDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;


@Service
public class CamerasPreviewServiceImpl implements CamerasPreviewService {
    @Autowired
    private SsVideoDao dao;

    @Override
    public JSONObject getUrl(CamerasPreviewQuery query) throws Exception {
        JSONObject jsonBody = new JSONObject();
        jsonBody.put("cameraIndexCode", query.getCameraIndexCode());
        jsonBody.put("streamType", 0);
        jsonBody.put("protocol", "hls");
        jsonBody.put("transmode", 1);
        jsonBody.put("expand", "streamform=ps");
        String result = HttpUtils.post(Api.CAMERAS_PREVIEW, jsonBody);

        return RespUtils.getData(result);
    }

    @Override
    public JSONObject getTalkUrl(CamerasPreviewQuery query) throws Exception {
        JSONObject jsonBody = new JSONObject();
        jsonBody.set("cameraIndexCode",query.getCameraIndexCode());
        jsonBody.set("protocol", query.getProtocol());
        String result = HttpUtils.post(Api.CAMERAS_PREVIEW_TALK, jsonBody);
        return RespUtils.getData(result);
    }

    @Override
    public JSONObject getPic(CamerasPreviewQuery query) throws Exception {
        JSONObject jsonBody = new JSONObject();
        jsonBody.set("cameraIndexCode",query.getCameraIndexCode());
        String result = HttpUtils.post(Api.CAMERAS_PREVIEW_PIC, jsonBody);
        return RespUtils.getData(result);
    }

    @Override
    public ArrayList<JSONObject> getUrlByStcd(String stcd) throws Exception {
        List<String> list = dao.getUrlByStcd(stcd);
        if(CollectionUtils.isNotEmpty(list)){
            ArrayList<JSONObject> jsonObjects = new ArrayList<>();
            JSONObject jsonBody = new JSONObject();
            for (int i = 0; i < list.size(); i++) {
                String cameraIndexCode = list.get(0);
                jsonBody.set("cameraIndexCode", cameraIndexCode);
                jsonBody.set("streamType", 0);
                jsonBody.set("protocol", "rtsp");
                jsonBody.set("transmode", 1);
                jsonBody.set("expand", "streamform=ps");
                String result = HttpUtils.post(Api.CAMERAS_PREVIEW, jsonBody);
                JSONObject data = RespUtils.getData(result);
                jsonObjects.add(data);
            }
            return jsonObjects;
        }
        return null;
    }

    @Override
    public JSONObject getUrlAddress(String indexCode) throws Exception {
        if(indexCode!=null&& !indexCode.equals("")){
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("cameraIndexCode",indexCode);
            jsonBody.put("streamType", 0);
            jsonBody.put("protocol", "hls");
            jsonBody.put("transmode", 1);
            jsonBody.put("expand", "streamform=ps");
            String result = HttpUtils.post(Api.CAMERAS_PREVIEW, jsonBody);
            return RespUtils.getData(result);
        }
        return null;
    }

    @Override
    public JSONObject getv1Url(String indexCode) throws Exception {
        if(indexCode!=null&& !indexCode.equals("")){
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("cameraIndexCode",indexCode);
            jsonBody.put("streamType", 0);
            jsonBody.put("protocol", "hls");
            jsonBody.put("transmode", 1);
            jsonBody.put("expand", "streamform=ps");
            String result = HttpUtils.post(Api.CAMERAS_PREVIEW_V1, jsonBody);
            return RespUtils.getData(result);
        }
        return null;
    }
}
