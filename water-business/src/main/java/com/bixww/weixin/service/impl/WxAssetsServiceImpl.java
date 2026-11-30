package com.bixww.weixin.service.impl;

import com.bixww.weixin.service.WxAssetsService;
import com.bixww.xcommon.vo.Page;
import java.io.File;
import java.io.IOException;
import java.util.List;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.material.WxMpMaterial;
import me.chanjar.weixin.mp.bean.material.WxMpMaterialArticleUpdate;
import me.chanjar.weixin.mp.bean.material.WxMpMaterialCountResult;
import me.chanjar.weixin.mp.bean.material.WxMpMaterialFileBatchGetResult;
import me.chanjar.weixin.mp.bean.material.WxMpMaterialNews;
import me.chanjar.weixin.mp.bean.material.WxMpMaterialNewsBatchGetResult;
import me.chanjar.weixin.mp.bean.material.WxMpMaterialUploadResult;
import me.chanjar.weixin.mp.bean.material.WxMpNewsArticle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import org.springframework.web.multipart.MultipartFile;

@Service
public class WxAssetsServiceImpl implements WxAssetsService {
   private static final Logger log = LoggerFactory.getLogger(WxAssetsServiceImpl.class);
   @Autowired
   WxMpService wxMpService;

   public WxMpMaterialCountResult materialCount(String appid) throws WxErrorException {
      log.info("从API获取素材总量");
      this.wxMpService.switchoverTo(appid);
      return this.wxMpService.getMaterialService().materialCount();
   }

   public WxMpMaterialNews materialNewsInfo(String appid, String mediaId) throws WxErrorException {
      log.info("从API获取图文素材详情,mediaId={}", mediaId);
      this.wxMpService.switchoverTo(appid);
      return this.wxMpService.getMaterialService().materialNewsInfo(mediaId);
   }

   public WxMpMaterialFileBatchGetResult materialFileBatchGet(String appid, String type, int page) throws WxErrorException {
      log.info("从API获取媒体素材列表,type={},page={}", type, page);
      this.wxMpService.switchoverTo(appid);
      Page p = new Page();
      int pageSize = (int)p.getSize();
      int offset = (page - 1) * pageSize;
      return this.wxMpService.getMaterialService().materialFileBatchGet(type, offset, pageSize);
   }

   public WxMpMaterialNewsBatchGetResult materialNewsBatchGet(String appid, int page) throws WxErrorException {
      log.info("从API获取媒体素材列表,page={}", page);
      this.wxMpService.switchoverTo(appid);
      Page p = new Page();
      int pageSize = (int)p.getSize();
      int offset = (page - 1) * pageSize;
      return this.wxMpService.getMaterialService().materialNewsBatchGet(offset, pageSize);
   }

   public WxMpMaterialUploadResult materialNewsUpload(String appid, List<WxMpNewsArticle> articles) throws WxErrorException {
      Assert.notEmpty(articles, "图文列表不得为空");
      log.info("上传图文素材...");
      this.wxMpService.switchoverTo(appid);
      WxMpMaterialNews news = new WxMpMaterialNews();
      news.setArticles(articles);
      return this.wxMpService.getMaterialService().materialNewsUpload(news);
   }

   public void materialArticleUpdate(String appid, WxMpMaterialArticleUpdate form) throws WxErrorException {
      log.info("更新图文素材...");
      this.wxMpService.switchoverTo(appid);
      this.wxMpService.getMaterialService().materialNewsUpdate(form);
   }

   public WxMpMaterialUploadResult materialFileUpload(String appid, String mediaType, String fileName, MultipartFile file) throws WxErrorException, IOException {
      log.info("上传媒体素材：{}", fileName);
      this.wxMpService.switchoverTo(appid);
      String originalFilename = file.getOriginalFilename();
      File tempFile = File.createTempFile(fileName + "--", originalFilename.contains(".") ? originalFilename.substring(originalFilename.lastIndexOf(".")) : ".tmp");
      try {
         file.transferTo(tempFile);
         WxMpMaterial wxMaterial = new WxMpMaterial();
         wxMaterial.setFile(tempFile);
         wxMaterial.setName(fileName);
         if ("video".equals(mediaType)) {
            wxMaterial.setVideoTitle(fileName);
         }
         return this.wxMpService.getMaterialService().materialFileUpload(mediaType, wxMaterial);
      } finally {
         if (tempFile.exists() && !tempFile.delete()) {
            log.warn("Failed to delete temporary material file: {}", tempFile.getAbsolutePath());
         }
      }
   }

   public boolean materialDelete(String appid, String mediaId) throws WxErrorException {
      log.info("删除素材，mediaId={}", mediaId);
      this.wxMpService.switchoverTo(appid);
      return this.wxMpService.getMaterialService().materialDelete(mediaId);
   }
}
