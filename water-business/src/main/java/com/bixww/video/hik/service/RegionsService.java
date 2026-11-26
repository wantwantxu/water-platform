package com.bixww.video.hik.service;

import cn.hutool.json.JSONObject;
import com.bixww.video.hik.query.RegionIndexCodeQuery;
import com.bixww.video.hik.query.SubRegionsQuery;

public interface RegionsService {

    public JSONObject root() throws Exception;

    public int listRegionPage(SubRegionsQuery query) throws Exception;

    public JSONObject listRegionIndexCode(RegionIndexCodeQuery query) throws Exception;

    JSONObject listRegionIndexCodeV1(RegionIndexCodeQuery query) throws Exception;

    JSONObject syncHierarchyWithCameras() throws Exception;
}
