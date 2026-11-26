package com.bixww.video.ys.service.impl;

import cn.hutool.http.HttpUtil;
import com.bixww.video.ys.config.Api;
import com.bixww.video.ys.config.ApiCode;
import com.bixww.video.ys.dto.GetTokenDto;
import com.bixww.video.ys.service.ConfigService;
import com.bixww.video.ys.utils.ApiResUtils;
import com.bixww.xcommon.util.JsonUtils;
import com.bixww.xcommon.util.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.cache.annotation.Cacheable;

import java.util.HashMap;
import java.util.Map;

@Service
public class ConfigServiceImpl implements ConfigService {
    @Override
    public GetTokenDto getToken() {
        Map<String, Object> params = new HashMap<>();
        params.put("appKey", "YOUR_YS_APP_KEY");
        params.put("appSecret", "YOUR_YS_APP_SECRET");
        String res = HttpUtil.post(Api.GET_TOKEN, params);
        String code = ApiResUtils.getCode(res);
        String data = ApiResUtils.getData(res);
        if(StringUtils.equals(ApiCode.SUCCESS, code)){
            GetTokenDto getTokenDto = JsonUtils.jsonToObj(data, GetTokenDto.class);
            return getTokenDto;
        }else{
            return null;
        }
    }

    @Override
    public GetTokenDto getSelfToken() {
        Map<String, Object> params = new HashMap<>();
        params.put("appKey", "YOUR_YS_SELF_APP_KEY");
        params.put("appSecret", "YOUR_YS_SELF_APP_SECRET");
        String res = HttpUtil.post(Api.GET_TOKEN, params);
        String code = ApiResUtils.getCode(res);
        String data = ApiResUtils.getData(res);
        if(StringUtils.equals(ApiCode.SUCCESS, code)){
            GetTokenDto getTokenDto = JsonUtils.jsonToObj(data, GetTokenDto.class);
            return getTokenDto;
        }else{
            return null;
        }
    }
}
