package com.bixww.weixin.service;

import java.io.IOException;
import java.util.List;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.bean.material.WxMpMaterialArticleUpdate;
import me.chanjar.weixin.mp.bean.material.WxMpMaterialCountResult;
import me.chanjar.weixin.mp.bean.material.WxMpMaterialFileBatchGetResult;
import me.chanjar.weixin.mp.bean.material.WxMpMaterialNews;
import me.chanjar.weixin.mp.bean.material.WxMpMaterialNewsBatchGetResult;
import me.chanjar.weixin.mp.bean.material.WxMpMaterialUploadResult;
import me.chanjar.weixin.mp.bean.material.WxMpNewsArticle;
import org.springframework.web.multipart.MultipartFile;

public interface WxAssetsService {
   WxMpMaterialCountResult materialCount(String var1) throws WxErrorException;

   WxMpMaterialNews materialNewsInfo(String var1, String var2) throws WxErrorException;

   WxMpMaterialFileBatchGetResult materialFileBatchGet(String var1, String var2, int var3) throws WxErrorException;

   WxMpMaterialNewsBatchGetResult materialNewsBatchGet(String var1, int var2) throws WxErrorException;

   WxMpMaterialUploadResult materialNewsUpload(String var1, List<WxMpNewsArticle> var2) throws WxErrorException;

   void materialArticleUpdate(String var1, WxMpMaterialArticleUpdate var2) throws WxErrorException;

   WxMpMaterialUploadResult materialFileUpload(String var1, String var2, String var3, MultipartFile var4) throws WxErrorException, IOException;

   boolean materialDelete(String var1, String var2) throws WxErrorException;
}
