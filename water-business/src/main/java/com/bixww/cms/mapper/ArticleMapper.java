package com.bixww.cms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bixww.cms.model.SsArticle;
import com.bixww.cms.query.ArticleQuery;
import com.bixww.xcommon.mybatis.query.QueryWrapperX;
import com.bixww.xcommon.util.StringUtils;
import com.bixww.xcommon.vo.Page;

public interface ArticleMapper extends BaseMapper<SsArticle> {
    default Page<SsArticle> list(Page<SsArticle> page, ArticleQuery query) {
        String title = query.getTitle();
        String categoryId = query.getCategoryId();
        String sortField = StringUtils.toUnderlineCase(StringUtils.blankToDefault(query.getSortField(),"create_time"));
        String sortOrder = StringUtils.blankToDefault(query.getSortOrder(),"desc");

        String orderColumn;
        switch (sortField) {
            case "create_time":
            case "createTime":
                orderColumn = "create_time";
                break;
            case "update_time":
            case "updateTime":
                orderColumn = "update_time";
                break;
            case "title":
                orderColumn = "title";
                break;
            case "id":
                orderColumn = "id";
                break;
            default:
                orderColumn = "create_time";
        }

        QueryWrapperX<SsArticle> queryWrapperX = new QueryWrapperX<>();

        if(StringUtils.isNotBlank(categoryId)){
            queryWrapperX.eqIfPresent("category_id", categoryId);
        }

        if(StringUtils.isNotBlank(title)){
            queryWrapperX.like("title", title);
        }

        if ("asc".equalsIgnoreCase(sortOrder)) {
            queryWrapperX.orderByAsc(orderColumn);
        } else {
            queryWrapperX.orderByDesc(orderColumn);
        }
        return selectPage(page, queryWrapperX);
    }
}
