package com.bixww.video.hik.service;

import cn.hutool.json.JSONObject;
import com.bixww.video.hik.query.CamerasPreviewQuery;

import java.util.ArrayList;

public interface CamerasPreviewService {

    public JSONObject getUrl(CamerasPreviewQuery query) throws Exception;

    public JSONObject getTalkUrl(CamerasPreviewQuery query) throws Exception;

    public ArrayList<JSONObject> getUrlByStcd(String stcd) throws Exception;

    public JSONObject getUrlAddress(String indexCode) throws Exception;

    JSONObject getv1Url(String indexCode) throws Exception;

    JSONObject getPic(CamerasPreviewQuery query) throws Exception;
}
