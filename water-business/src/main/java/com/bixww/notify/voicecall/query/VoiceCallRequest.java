package com.bixww.notify.voicecall.query;

import com.bixww.notify.api.v1.dto.NotifyTplParams;

import java.util.List;

public class VoiceCallRequest extends NotifyTplParams {
    private List<String> phoneList;      // 被叫手机号

    public List<String> getPhoneList() {
        return phoneList;
    }

    public void setPhoneList(List<String> phoneList) {
        this.phoneList = phoneList;
    }
}
