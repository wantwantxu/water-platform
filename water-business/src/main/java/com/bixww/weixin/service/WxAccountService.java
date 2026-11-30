package com.bixww.weixin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bixww.weixin.model.WxAccount;
import com.bixww.xcommon.vo.IPage;
import java.io.Serializable;
import java.util.Collection;

public interface WxAccountService extends IService<WxAccount> {
   IPage<WxAccount> queryPage(IPage<WxAccount> var1, String var2);

   boolean save(WxAccount var1);

   boolean batchRemoveByIds(Collection<? extends Serializable> var1);
}
