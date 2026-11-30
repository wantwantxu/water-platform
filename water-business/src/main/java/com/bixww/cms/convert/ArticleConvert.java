package com.bixww.cms.convert;

import com.bixww.cms.dto.Article;
import com.bixww.cms.dto.ArticleList;
import com.bixww.cms.model.SsArticle;
import com.bixww.xcommon.vo.Page;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface ArticleConvert {

    ArticleConvert INSTANCE = Mappers.getMapper(ArticleConvert.class);

    Article convert(SsArticle ssArticle);

    SsArticle convert(Article article);

    Page<ArticleList> convert(Page<SsArticle> page);
}
