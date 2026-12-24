package com.bixww.cms.service.impl;

import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.bixww.cms.convert.ArticleConvert;
import com.bixww.cms.dao.ArticleDao;
import com.bixww.cms.dto.Article;
import com.bixww.cms.dto.ArticleFilesDto;
import com.bixww.cms.dto.ArticleList;
import com.bixww.cms.mapper.ArticleMapper;
import com.bixww.cms.mapper.SsArticleFilesMapper;
import com.bixww.cms.model.SsArticle;
import com.bixww.cms.model.SsArticleFiles;
import com.bixww.cms.query.ArticleQuery;
import com.bixww.cms.service.ArticleService;
import com.bixww.cms.service.TemplateMsgService;
import com.bixww.xcommon.util.DateUtils;
import com.bixww.xcommon.vo.Page;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ArticleServiceImpl implements ArticleService {
    @Autowired
    private ArticleMapper articleMapper;
    @Autowired
    private TemplateMsgService templateMsgService;
    @Autowired
    private ArticleDao articleDao;
    @Autowired
    private SsArticleFilesMapper articleFilesMapper;

    @Override
    public Page<ArticleList> list(Page<SsArticle> page, ArticleQuery query) {
        Page<SsArticle> articlePage = articleMapper.list(page, query);

        Page<ArticleList> listPage = ArticleConvert.INSTANCE.convert(articlePage);
        if (listPage != null) {
            List<ArticleList> articleLists = listPage.getRecords();
            for (ArticleList articleList : articleLists) {
                if (StringUtils.isNotBlank(articleList.getId())){
                    ArticleQuery articleQuery = new ArticleQuery();
                    articleQuery.setFileId(articleList.getId());

                    ArticleFilesDto articleFilesDto = articleDao.getSsArticleFilesData(articleQuery);
                    if (articleFilesDto != null){
                        articleList.setFileId(articleFilesDto.getArticleId());
                        articleList.setFileName(articleFilesDto.getFilePath());
                    }
                }
            }
        }
        return listPage;
    }

    @Override
    public Article get(String id) {
        return ArticleConvert.INSTANCE.convert(articleMapper.selectById(id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertArticle(Article article) {
        SsArticle ssArticle = ArticleConvert.INSTANCE.convert(article);
        ssArticle.setId(StringUtils.isNotBlank(article.getFileId()) ? article.getFileId() : UUID.randomUUID().toString().replace("-", ""));
        ssArticle.setCreateTime(DateUtils.now());
        int count = articleMapper.insert(ssArticle);
        if (count > 0 && StringUtils.isNotBlank(article.getFileId())) {
            int linked = articleFilesMapper.update(null, new UpdateWrapper<SsArticleFiles>()
                    .eq("id", article.getFileId())
                    .set("article_id", ssArticle.getId()));
            if (linked == 0) {
                throw new IllegalArgumentException("文章附件不存在");
            }
        }

        String id = null;
        if (StringUtils.isBlank(article.getFileId())){
            id = ssArticle.getId();
        }else {
            ArticleQuery articleQuery = new ArticleQuery();
            articleQuery.setFileId(ssArticle.getId());
            ArticleFilesDto ssArticleFilesData = articleDao.getSsArticleFilesData(articleQuery);
            if (ssArticleFilesData != null){
                id = ssArticleFilesData.getArticleId();
            }
        }

        if(count > 0){
            JSONObject jsonObject = new JSONObject();
            jsonObject.set("id", id);
            jsonObject.set("title", ssArticle.getTitle());
            jsonObject.set("content", ssArticle.getDescr());
            jsonObject.set("noticeType", article.getNoticeType());
            templateMsgService.send(jsonObject.toString());
        }
        article.setId(ssArticle.getId());
        return count;
    }

    @Override
    public int delete(ArticleQuery query) {
        return articleMapper.deleteById(query.getId());
    }

    @Override
    public int update(Article article) {
        SsArticle ssArticle = ArticleConvert.INSTANCE.convert(article);
        ssArticle.setUpdateTime(DateUtils.now());
        return articleMapper.updateById(ssArticle);
    }

    @Override
    public String queryArticleData(Article article) {
        String articleType = null;
        SsArticle ssArticle = articleMapper.selectById(article.getId());
        if (ssArticle == null) {
            return null;
        }
        if (StringUtils.isNotBlank(ssArticle.getDescr())){
            articleType = "text";
        }else {
            ArticleQuery articleQuery = new ArticleQuery();
            articleQuery.setFileId(ssArticle.getId());
            ArticleFilesDto ssArticleFilesData = articleDao.getSsArticleFilesData(articleQuery);
            if (ssArticleFilesData != null){
                if (ssArticleFilesData.getFilePath() != null && ".pdf".equals(ssArticleFilesData.getType())){
                    articleType = "pdf";
                }
            }
        }
        return articleType;
    }

    @Override
    public int saveFile(SsArticleFiles file) {
        return articleFilesMapper.insert(file);
    }

    @Override
    public SsArticleFiles getFile(String id) {
        return articleFilesMapper.selectById(id);
    }
}
