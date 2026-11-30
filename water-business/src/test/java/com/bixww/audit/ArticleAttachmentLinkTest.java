package com.bixww.audit;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.bixww.cms.dao.ArticleDao;
import com.bixww.cms.dto.Article;
import com.bixww.cms.dto.ArticleFilesDto;
import com.bixww.cms.mapper.ArticleMapper;
import com.bixww.cms.mapper.SsArticleFilesMapper;
import com.bixww.cms.model.SsArticle;
import com.bixww.cms.model.SsArticleFiles;
import com.bixww.cms.query.ArticleQuery;
import com.bixww.cms.service.TemplateMsgService;
import com.bixww.cms.service.impl.ArticleServiceImpl;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ArticleAttachmentLinkTest {
    @Test
    void fileBasedArticleLinksUploadedAttachmentBeforeNotification() {
        ArticleMapper articleMapper = mock(ArticleMapper.class);
        SsArticleFilesMapper filesMapper = mock(SsArticleFilesMapper.class);
        ArticleDao articleDao = mock(ArticleDao.class);
        TemplateMsgService templateMsgService = mock(TemplateMsgService.class);
        when(articleMapper.insert(any(SsArticle.class))).thenReturn(1);
        when(filesMapper.update(any(), any(UpdateWrapper.class))).thenReturn(1);
        ArticleFilesDto attachment = new ArticleFilesDto();
        attachment.setArticleId("file-id");
        when(articleDao.getSsArticleFilesData(any(ArticleQuery.class))).thenReturn(attachment);
        ArticleServiceImpl service = service(articleMapper, filesMapper, articleDao, templateMsgService);
        Article article = new Article();
        article.setFileId("file-id");
        article.setTitle("audit");
        article.setNoticeType("notice");

        assertThat(service.insertArticle(article)).isEqualTo(1);

        ArgumentCaptor<UpdateWrapper<SsArticleFiles>> wrapper = ArgumentCaptor.forClass(UpdateWrapper.class);
        verify(filesMapper).update(any(), wrapper.capture());
        assertThat(wrapper.getValue().getSqlSet()).startsWith("article_id=");
        assertThat(wrapper.getValue().getSqlSegment()).contains("id =");
        assertThat(wrapper.getValue().getParamNameValuePairs().values())
                .containsExactly("file-id", "file-id");
        verify(templateMsgService).send(any(String.class));
        assertThat(article.getId()).isEqualTo("file-id");
    }

    @Test
    void missingAttachmentRejectsFileBasedArticle() {
        ArticleMapper articleMapper = mock(ArticleMapper.class);
        SsArticleFilesMapper filesMapper = mock(SsArticleFilesMapper.class);
        when(articleMapper.insert(any(SsArticle.class))).thenReturn(1);
        when(filesMapper.update(any(), any(UpdateWrapper.class))).thenReturn(0);
        ArticleServiceImpl service = service(articleMapper, filesMapper, mock(ArticleDao.class), mock(TemplateMsgService.class));
        Article article = new Article();
        article.setFileId("missing-file");

        assertThatThrownBy(() -> service.insertArticle(article))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("文章附件不存在");
    }

    private ArticleServiceImpl service(ArticleMapper articleMapper, SsArticleFilesMapper filesMapper,
                                       ArticleDao articleDao, TemplateMsgService templateMsgService) {
        ArticleServiceImpl service = new ArticleServiceImpl();
        ReflectionTestUtils.setField(service, "articleMapper", articleMapper);
        ReflectionTestUtils.setField(service, "articleFilesMapper", filesMapper);
        ReflectionTestUtils.setField(service, "articleDao", articleDao);
        ReflectionTestUtils.setField(service, "templateMsgService", templateMsgService);
        return service;
    }
}
