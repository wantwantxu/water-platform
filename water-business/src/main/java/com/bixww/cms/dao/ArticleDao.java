package com.bixww.cms.dao;

import com.bixww.cms.dto.ArticleFilesDto;
import com.bixww.cms.query.ArticleQuery;
import org.apache.ibatis.annotations.Param;

public interface ArticleDao {

    ArticleFilesDto list(@Param("query") ArticleQuery query);

    ArticleFilesDto getData(@Param("query") ArticleQuery query);

    ArticleFilesDto getSsArticleFilesData(@Param("query") ArticleQuery query);
}
