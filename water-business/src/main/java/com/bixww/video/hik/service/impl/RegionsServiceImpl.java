package com.bixww.video.hik.service.impl;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.bixww.video.hik.config.Api;
import com.bixww.video.hik.query.RegionIndexCodeQuery;
import com.bixww.video.hik.query.SubRegionsQuery;
import com.bixww.video.hik.service.RegionsService;
import com.bixww.video.hik.utils.HttpUtils;
import com.bixww.video.hik.utils.RespUtils;
import com.bixww.video.ss.mapper.SsVideoHierarchyMapper;
import com.bixww.video.ss.mapper.SsVideoMapper;
import com.bixww.video.ss.model.SsVideo;
import com.bixww.video.ss.model.SsVideoHierarchy;
import com.bixww.video.ss.model.SsVideoStcd;
import com.bixww.xcommon.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class RegionsServiceImpl implements RegionsService {

    private static final String TREE_CODE_DEFAULT = "0";
    private static final String ROOT_PARENT_INDEX_CODE = "-1";
    private static final String NODE_TYPE_REGION = "region";
    private static final String NODE_TYPE_CAMERA = "camera";
    private static final String RESOURCE_TYPE_CAMERA = "camera";

    @Autowired
    private SsVideoMapper ssVideoMapper;

    @Autowired
    private SsVideoHierarchyMapper ssVideoHierarchyMapper;

    @Override
    public JSONObject root() throws Exception {
        JSONObject jsonBody = new JSONObject();
        jsonBody.put("treeCode", TREE_CODE_DEFAULT);
        String result = HttpUtils.post(Api.REGIONS_ROOT, jsonBody);
        return RespUtils.getData(result);
    }

    @Override
    @Transactional
    public int listRegionPage(SubRegionsQuery query) throws Exception {

        JSONObject jsonBody = new JSONObject();
        List<String> regionIndexCodeList = query.getRegionIndexCode();
        int count = 0;
        for (String s : regionIndexCodeList) {
            jsonBody.put("regionIndexCode", s);
            jsonBody.put("resourceType", RESOURCE_TYPE_CAMERA);
            jsonBody.put("pageNo", query.getPageNo());
            jsonBody.put("pageSize", query.getTotal());
            String result = HttpUtils.post(Api.RESOURCE_SUBREGIONS, jsonBody);
            String list = RespUtils.getData(result).getStr("list");
            List<JSONObject> jsonObjects = JSON.parseArray(list, JSONObject.class);
            ArrayList<SsVideo> videoArrayList = new ArrayList<SsVideo>();
            ArrayList<SsVideoStcd> videoStcds = new ArrayList<>();
            for (JSONObject jsonObject : jsonObjects) {
                SsVideo ssVideo = new SsVideo();
                SsVideoStcd ssVideoStcd = new SsVideoStcd();
                ssVideo.setRegionIndexCode(jsonObject.getStr("regionIndexCode"));
                ssVideo.setIndexCode(jsonObject.getStr("indexCode"));
                ssVideo.setName(jsonObject.getStr("name"));
                ssVideo.setParentIndexCode(jsonObject.getStr("parentIndexCode"));
                ssVideo.setResourceType(jsonObject.getStr("resourceType"));
                ssVideo.setRegionName(jsonObject.getStr("regionName"));
                ssVideoStcd.setIndexCode(jsonObject.getStr("indexCode"));
                videoArrayList.add(ssVideo);
                videoStcds.add(ssVideoStcd);
            }
            ssVideoMapper.deleteSsVideo();
            for (SsVideo ssVideo : videoArrayList) {
                count += ssVideoMapper.insert(ssVideo);
            }
        }
        return count;
    }

    @Override
    public JSONObject listRegionIndexCode(RegionIndexCodeQuery query) throws Exception {
        List<String> list = new ArrayList<>();
        list.add("root000000");
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("resourceType", "region");
        jsonObject.put("parentIndexCodes", list);
        jsonObject.put("isSubRegion", true);
        jsonObject.put("pageNo", query.getPageNo());
        jsonObject.put("pageSize", query.getPageSize());
        String result = HttpUtils.post(Api.RESOURCE_REGIONINDEXCODE, jsonObject);
        return RespUtils.getData(result);
    }

    @Override
    public JSONObject listRegionIndexCodeV1(RegionIndexCodeQuery query) throws Exception {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("treeCode", TREE_CODE_DEFAULT);
        jsonObject.put("pageNo", query.getPageNo());
        jsonObject.put("pageSize", query.getPageSize());
        String result = HttpUtils.post(Api.RESOURCE_REGIONINDEXCODE_V1, jsonObject);
        return RespUtils.getData(result);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public JSONObject syncHierarchyWithCameras() throws Exception {
        ssVideoHierarchyMapper.deleteAll();

        SyncContext context = new SyncContext();
        List<JSONObject> rootUnits = getChildUnitsWithCamera(ROOT_PARENT_INDEX_CODE, TREE_CODE_DEFAULT);
        for (JSONObject rootUnit : rootUnits) {
            String rootCode = rootUnit.getStr("indexCode");
            if (StringUtils.isBlank(rootCode) || !context.regionCodeSet.add(rootCode)) {
                continue;
            }
            SsVideoHierarchy rootNode = saveHierarchyNode(rootUnit, 0L, 1, "");
            context.regionCount++;
            syncRegionTree(rootNode, TREE_CODE_DEFAULT, context);
        }

        JSONObject result = new JSONObject();
        result.put("regionCount", context.regionCount);
        result.put("cameraCount", context.cameraCount);
        return result;
    }

    private void syncRegionTree(SsVideoHierarchy currentNode, String treeCode, SyncContext context) throws Exception {
        if (currentNode == null || StringUtils.isBlank(currentNode.getCode())) {
            return;
        }
        if (!context.visitedRegionCodeSet.add(currentNode.getCode())) {
            return;
        }

        List<JSONObject> childUnits = getChildUnitsWithCamera(currentNode.getCode(), treeCode);
        if (childUnits.isEmpty()) {
            List<JSONObject> cameras = listCamerasByRegion(currentNode, treeCode, context.cameraCodeSet);
            if (!cameras.isEmpty()) {
                currentNode.setLeaf(Boolean.FALSE);
                ssVideoHierarchyMapper.updateById(currentNode);

                int cameraDepth = currentNode.getDepth() == null ? 1 : currentNode.getDepth() + 1;
                Long currentId = currentNode.getId() == null ? 0L : currentNode.getId();
                for (JSONObject camera : cameras) {
                    saveCameraNode(camera, currentId, cameraDepth, currentNode.getPath());
                    context.cameraCount++;
                }
            }
            return;
        }

        currentNode.setLeaf(Boolean.FALSE);
        ssVideoHierarchyMapper.updateById(currentNode);

        int nextDepth = currentNode.getDepth() == null ? 1 : currentNode.getDepth() + 1;
        Long currentId = currentNode.getId() == null ? 0L : currentNode.getId();
        for (JSONObject childUnit : childUnits) {
            String childCode = childUnit.getStr("indexCode");
            if (StringUtils.isBlank(childCode) || !context.regionCodeSet.add(childCode)) {
                continue;
            }
            SsVideoHierarchy childNode = saveHierarchyNode(childUnit, currentId, nextDepth, currentNode.getPath());
            context.regionCount++;
            syncRegionTree(childNode, treeCode, context);
        }
    }

    private SsVideoHierarchy saveHierarchyNode(JSONObject unit, Long parentId, int depth, String parentPath) {
        SsVideoHierarchy node = new SsVideoHierarchy();
        String code = unit.getStr("indexCode");
        node.setParentId(parentId);
        node.setNodeType(NODE_TYPE_REGION);
        node.setCode(code);
        node.setName(unit.getStr("name"));
        node.setDepth(depth);
        node.setPath(buildPath(parentPath, code));
        node.setLeaf(Boolean.TRUE);
        ssVideoHierarchyMapper.insert(node);
        return node;
    }

    private SsVideoHierarchy saveCameraNode(JSONObject camera, Long parentId, int depth, String parentPath) {
        SsVideoHierarchy node = new SsVideoHierarchy();
        String code = getCameraIndexCode(camera);
        node.setParentId(parentId);
        node.setNodeType(NODE_TYPE_CAMERA);
        node.setCode(code);
        node.setName(getCameraName(camera));
        node.setDepth(depth);
        node.setPath(buildPath(parentPath, code));
        node.setLeaf(Boolean.TRUE);
        ssVideoHierarchyMapper.insert(node);
        return node;
    }

    private List<JSONObject> getChildUnitsWithCamera(String parentIndexCode, String treeCode) throws Exception {
        JSONObject jsonBody = new JSONObject();
        jsonBody.put("parentIndexCode", parentIndexCode);
        jsonBody.put("treeCode", treeCode);
        String result = HttpUtils.post(Api.RESOURCE_CHILD_UNITS_WITH_CAMERA, jsonBody);
        return parseListFromData(RespUtils.getData(result));
    }

    private List<JSONObject> listCamerasByRegion(SsVideoHierarchy regionNode, String treeCode, Set<String> cameraCodeSet) throws Exception {
        JSONObject jsonBody = new JSONObject();
        jsonBody.put("treeCode", treeCode);
        jsonBody.put("regionIndexCodes", regionNode.getCode());
        String result = HttpUtils.post(Api.RESOURCE_ALL_CAMERAS_BY_UNIT_INDEX_CODES, jsonBody);
        List<JSONObject> cameras = parseListFromData(RespUtils.getData(result));

        List<JSONObject> videoNodes = new ArrayList<>();
        for (JSONObject camera : cameras) {
            String cameraIndexCode = getCameraIndexCode(camera);
            if (StringUtils.isBlank(cameraIndexCode) || !cameraCodeSet.add(cameraIndexCode)) {
                continue;
            }

            videoNodes.add(camera);
        }
        return videoNodes;
    }

    private String getCameraIndexCode(JSONObject camera) {
        String cameraIndexCode = camera.getStr("cameraIndexCode");
        if (StringUtils.isBlank(cameraIndexCode)) {
            cameraIndexCode = camera.getStr("indexCode");
        }
        return cameraIndexCode;
    }

    private String getCameraName(JSONObject camera) {
        String cameraName = camera.getStr("cameraName");
        if (StringUtils.isBlank(cameraName)) {
            cameraName = camera.getStr("name");
        }
        return cameraName;
    }

    private List<JSONObject> parseListFromData(JSONObject data) {
        JSONArray list = data == null ? null : data.getJSONArray("list");
        if (list == null || list.isEmpty()) {
            return new ArrayList<>();
        }
        return JSONUtil.toList(list, JSONObject.class);
    }

    private String buildPath(String parentPath, String currentCode) {
        if (StringUtils.isBlank(parentPath)) {
            return "/" + currentCode;
        }
        return parentPath + "/" + currentCode;
    }

    private static class SyncContext {
        private int regionCount;
        private int cameraCount;
        private final Set<String> regionCodeSet = new HashSet<>();
        private final Set<String> visitedRegionCodeSet = new HashSet<>();
        private final Set<String> cameraCodeSet = new HashSet<>();
    }
}


