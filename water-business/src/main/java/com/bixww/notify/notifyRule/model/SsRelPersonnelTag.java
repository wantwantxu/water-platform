package com.bixww.notify.notifyRule.model;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("SS_REL_PERSONNEL_TAG")
public class SsRelPersonnelTag {
    private Integer personnelId;
    private Integer tagId;

    public Integer getPersonnelId() {
        return personnelId;
    }

    public void setPersonnelId(Integer personnelId) {
        this.personnelId = personnelId;
    }

    public Integer getTagId() {
        return tagId;
    }

    public void setTagId(Integer tagId) {
        this.tagId = tagId;
    }
}
