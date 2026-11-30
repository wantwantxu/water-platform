package com.bixww.weixin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.bixww.weixin.mapper.WxAccountMapper;
import com.bixww.weixin.model.WxAccount;
import com.bixww.weixin.service.WxAccountService;
import com.bixww.xcommon.vo.IPage;
import java.io.Serializable;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.PostConstruct;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.config.WxMpConfigStorage;
import me.chanjar.weixin.mp.config.impl.WxMpDefaultConfigImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationAdapter;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

@Service("wxAccountService")
public class WxAccountServiceImpl extends ServiceImpl<WxAccountMapper, WxAccount> implements WxAccountService {
   Logger logger = LoggerFactory.getLogger(this.getClass());
   @Autowired
   WxMpService wxMpService;
   @Autowired
   WxAccountMapper wxAccountMapper;

   public IPage<WxAccount> queryPage(IPage<WxAccount> page, String name) {
      return this.wxAccountMapper.list(page, name);
   }

   @PostConstruct
   public void loadWxMpConfigStorages() {
      this.logger.info("加载公众号配置...");
      try {
         List<WxAccount> accountList = this.list();
         if (accountList != null && !accountList.isEmpty()) {
            this.logger.info("加载到{}条公众号配置", accountList.size());
            accountList.forEach(this::addAccountToRuntime);
            this.logger.info("公众号配置加载完成");
         } else {
            this.logger.info("未读取到公众号配置，请在管理后台添加");
         }
      } catch (Exception e) {
         // 库表未迁移（如 ss_wx_account 不存在）时不阻断应用启动，仍可使用 yml 中的 wx.mp.configs
         this.logger.warn("从数据库加载公众号配置失败，将仅使用 application 配置: {}", e.getMessage());
      }
   }

   @Transactional(rollbackFor = Exception.class)
   public boolean save(WxAccount entity) {
      Assert.notNull(entity, "WxAccount不得为空");
      String appid = entity.getAppid();
      WxAccount existing = this.getById(appid);
      if (existing != null) {
         if (!StringUtils.hasText(entity.getSecret()) || "******".equals(entity.getSecret())) {
            entity.setSecret(existing.getSecret());
         }
         if (!StringUtils.hasText(entity.getToken()) || "******".equals(entity.getToken())) {
            entity.setToken(existing.getToken());
         }
         if (!StringUtils.hasText(entity.getAesKey()) || "******".equals(entity.getAesKey())) {
            entity.setAesKey(existing.getAesKey());
         }
         this.logger.info("更新公众号配置");
         boolean updated = SqlHelper.retBool(((WxAccountMapper)this.baseMapper).updateById(entity));
         if (updated) {
            afterCommit(() -> replaceRuntimeAccount(entity));
         }
         return updated;
      } else {
         this.logger.info("新增公众号配置");
         boolean inserted = SqlHelper.retBool(((WxAccountMapper)this.baseMapper).insert(entity));
         if (inserted) {
            afterCommit(() -> replaceRuntimeAccount(entity));
         }
         return inserted;
      }
   }

   @Transactional(rollbackFor = Exception.class)
   public boolean batchRemoveByIds(Collection<? extends Serializable> idList) {
      Assert.notEmpty(idList, "WxAccount不得为空");
      this.logger.info("同步移除公众号配置");
      boolean removed = SqlHelper.retBool(((WxAccountMapper)this.baseMapper).deleteBatchIds(idList));
      if (removed) {
         afterCommit(() -> idList.forEach(id -> removeRuntimeAccount((String) id)));
      }
      return removed;
   }

   private void afterCommit(Runnable action) {
      if (!TransactionSynchronizationManager.isSynchronizationActive()) {
         action.run();
         return;
      }
      TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronizationAdapter() {
         @Override
         public void afterCommit() {
            action.run();
         }
      });
   }

   private synchronized void replaceRuntimeAccount(WxAccount entity) {
      this.wxMpService.removeConfigStorage(entity.getAppid());
      this.addAccountToRuntime(entity);
   }

   private synchronized void removeRuntimeAccount(String appid) {
      this.wxMpService.removeConfigStorage(appid);
   }

   private synchronized void addAccountToRuntime(WxAccount entity) {
      String appid = entity.getAppid();
      WxMpDefaultConfigImpl config = entity.toWxMpConfigStorage();

      try {
         this.wxMpService.addConfigStorage(appid, config);
      } catch (NullPointerException var6) {
         this.logger.info("需初始化configStorageMap...");
         Map<String, WxMpConfigStorage> configStorages = new HashMap(4);
         configStorages.put(appid, config);
         this.wxMpService.setMultiConfigStorages(configStorages, appid);
      }

   }
}
