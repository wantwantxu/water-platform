package com.bixww.weixin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.weixin.model.WxUser;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import com.bixww.xcommon.util.StringUtils;
import com.bixww.xcommon.vo.IPage;
import com.bixww.xcommon.vo.Page;

import java.util.List;

public interface WxUserMapper extends BaseMapper<WxUser> {

    default WxUser getOne(String openid) {
        return selectOne(new QueryWrapperX<WxUser>().eq("openid", openid));
    }

    default List<WxUser> listAll() {
        return selectList(new QueryWrapperX<WxUser>().orderByDesc("name"));
    }

    default IPage<WxUser> list(Page<WxUser> page, String openid, String name, String mobile, String status) {
        QueryWrapperX<WxUser> qw = new QueryWrapperX<WxUser>()
                .like(StringUtils.isNotBlank(name), "name", name)
                .eq(StringUtils.isNotBlank(mobile), "mobile", mobile)
                .eq(StringUtils.isNotBlank(status), "status", status)
                .orderByDesc("name");
        if (StringUtils.isNotBlank(openid)) {
            qw.eq("openid", openid);
        }
        return this.selectPage(page, qw);
    }
}
