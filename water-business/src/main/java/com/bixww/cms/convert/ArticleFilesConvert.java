package com.bixww.cms.convert;

import com.bixww.cms.dto.ArticleFilesDto;
import com.bixww.cms.model.SsArticleFiles;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface ArticleFilesConvert {

    ArticleFilesConvert INSTANCE = Mappers.getMapper(ArticleFilesConvert.class);

    ArticleFilesDto convert(SsArticleFiles articleFiles);

    List<ArticleFilesDto> convert(List<SsArticleFiles> list);
}
