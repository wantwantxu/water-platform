package com.bixww.notify.sms4j.dto;


import com.bixww.notify.api.v1.dto.NotifyTplParams;

import java.util.List;

public class WechatWorkRequest extends NotifyTplParams {
    private List<String> phoneList;

    public List<String> getPhoneList() {
        return phoneList;
    }

    public void setPhoneList(List<String> phoneList) {
        this.phoneList = phoneList;
    }
}
