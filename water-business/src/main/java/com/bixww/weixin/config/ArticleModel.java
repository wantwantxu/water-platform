package com.bixww.weixin.config;

public enum ArticleModel {
    ARTICLE("article"),UPLOAD("upload");

    private String model;

    private ArticleModel(String model){
        this.model = model;
    }

    public String getModel() {
        return this.model;
    }
}
