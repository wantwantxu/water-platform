package com.bixww.cms.service;

import com.bixww.cms.dto.Article;
import com.bixww.cms.dto.ArticleList;
import com.bixww.cms.model.SsArticle;
import com.bixww.cms.model.SsArticleFiles;
import com.bixww.cms.query.ArticleQuery;
import com.bixww.xcommon.vo.IPage;
import com.bixww.xcommon.vo.Page;

public interface ArticleService {

    IPage<ArticleList> list(Page<SsArticle> page, ArticleQuery query);

    Article get(String id);

    int insertArticle(Article article);

    int delete(ArticleQuery query);

    int update(Article article);

    String queryArticleData(Article article);

    int saveFile(SsArticleFiles file);

    SsArticleFiles getFile(String id);
}
