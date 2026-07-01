package com.example.remember.models;

import cn.bmob.v3.BmobObject;
import java.io.Serializable;

public class Diary extends BmobObject implements Serializable {
    private long id; // 增加本地 ID 兼容
    private String userId; // 增加本地用户 ID 兼容
    private String title;
    private String content;
    private String date;
    private String weather;
    private String mood;
    private User user; // 关联 Bmob 中的用户对象

    public static final String[] WEATHERS = {"晴", "多云", "阴", "雨", "雪", "雾"};
    public static final String[] MOODS = {"开心", "平静", "一般", "难过", "兴奋", "疲惫"};

    public Diary() {}

    // 增加 Getter 和 Setter 解决编译错误
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getWeather() { return weather; }
    public void setWeather(String weather) { this.weather = weather; }

    public String getMood() { return mood; }
    public void setMood(String mood) { this.mood = mood; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}