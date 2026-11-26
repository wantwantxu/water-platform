package com.bixww.video.sn.service.impl;


import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.bixww.video.sn.config.Api;
import com.bixww.video.sn.config.TokenConfig;
import com.bixww.video.sn.service.TokenService;
import com.bixww.video.ss.model.SsVideoStcd;
import com.bixww.xcommon.util.JsonUtils;
import org.springframework.stereotype.Service;
import cn.hutool.http.HttpUtil;
import java.util.HashMap;
import java.util.Map;

@Service
public class TokenServiceImpl implements TokenService {

    @Override
    public String getToken() {
        Map<String,Object> map = new HashMap<>();
        map.put("username",TokenConfig.USERNAME);
        map.put("password",TokenConfig.PASSWORD);
        map.put("grant_type",TokenConfig.GRANT_TYPE);
        map.put("uuid",TokenConfig.getUUID());
        Map<String, String> headersMap = new HashMap<>();
        headersMap.put("Authorization",TokenConfig.Authorization);

        String res = HttpUtil.createPost(Api.AUTHORIZATION_URL).addHeaders(headersMap).form(map).execute().body();

        return res;
    }

    @Override
    public String getVideoList(String token, SsVideoStcd ssVideoStcd) {
        JSONObject jsonObject = JSONUtil.parseObj(token);
        String token_type = (String)jsonObject.get("token_type");
        String access_token = (String)jsonObject.get("access_token");
        String name = ssVideoStcd.getStnm();
        Map<String,Object> map = new HashMap<>();
        map.put("name",name);
        Map<String, String> headersMap = new HashMap<>();
        headersMap.put("Authorization",token_type+" "+access_token);
        String res = HttpUtil.createPost(Api.VIDEO_LIST_URL).addHeaders(headersMap).form(map).execute().body();
        return res;
    }

    @Override
    public String getVideoAddress(String token,String videoList) {
        HashMap<String,Object> hashMap = JsonUtils.jsonToObj(videoList, HashMap.class);
        Object data = hashMap.get("data");
        HashMap<String,Object> hashMap1= JsonUtils.jsonToObj(data.toString(), HashMap.class);
        Object list = hashMap1.get("list");
        String[] split = list.toString().split(",");
        String substring = null;
        if (split.length > 4){
            substring  = list.toString().substring(list.toString().length() / 2+1, list.toString().length()-1);
        }else {
            substring = list.toString().substring(1, list.toString().length()-1);
        }
        HashMap<String,Object> hashMap2= JsonUtils.jsonToObj(substring, HashMap.class);
        String deviceId = hashMap2.get("deviceId").toString();
        String channelId = hashMap2.get("channelId").toString();
        Map<String,Object> map = new HashMap<>();


        map.put("deviceId",deviceId);
        map.put("channelId",channelId);
//        map.put("type","");
        map.put("protocol","ws_flv");
        Map<String, String> headersMap = new HashMap<>();
        JSONObject jsonObject = JSONUtil.parseObj(token);
        String token_type = (String)jsonObject.get("token_type");
        String access_token = (String)jsonObject.get("access_token");
        headersMap.put("Authorization",token_type+" "+access_token);
        String res = HttpUtil.createGet(Api.VIDEO_PLAY_URL).addHeaders(headersMap).form(map).execute().body();
        return res;
    }


}
