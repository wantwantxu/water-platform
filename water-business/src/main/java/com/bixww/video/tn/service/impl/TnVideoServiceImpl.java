package com.bixww.video.tn.service.impl;

import cn.hutool.http.HttpUtil;
import com.bixww.video.tn.dto.GetAccessToken;
import com.bixww.video.tn.service.TnVideoService;
import com.bixww.video.tn.config.Api;
import com.bixww.video.ys.config.ApiCode;
import com.bixww.video.ys.utils.ApiResUtils;
import com.bixww.xcommon.util.JsonUtils;
import com.bixww.xcommon.util.StringUtils;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class TnVideoServiceImpl implements TnVideoService {

    @Override
    public GetAccessToken getToken() {
        Map<String, Object> params = new HashMap<>();
        params.put("username", "demo");
        params.put("password", "CHANGE_ME");
        String res = HttpUtil.get(Api.GET_ACCESSTOKEN, params);
        String code = ApiResUtils.getCode(res);
        String data = ApiResUtils.getData(res);
        if(StringUtils.equals(ApiCode.ZXSLSUCCESS, code)){
            GetAccessToken getTokenDto = JsonUtils.jsonToObj(data, GetAccessToken.class);
            return getTokenDto;
        }else{
            return null;
        }
    }
}
