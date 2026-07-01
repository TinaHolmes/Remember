package com.example.remember.models;

import cn.bmob.v3.BmobUser;

public class User extends BmobUser {
    
    // 用长字符串直接存储图片的 Base64 数据，避开 Bmob 文件域名限制
    private String avatarData; 

    public User() {}

    public String getAvatarData() {
        return avatarData;
    }

    public void setAvatarData(String avatarData) {
        this.avatarData = avatarData;
    }
}