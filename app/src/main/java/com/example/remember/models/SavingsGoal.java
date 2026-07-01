package com.example.remember.models;

import cn.bmob.v3.BmobObject;

public class SavingsGoal extends BmobObject {
    private String userId;
    private String title;
    private Double targetAmount;
    private Double currentAmount;
    private User user;

    public SavingsGoal() {}

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Double getTargetAmount() { return targetAmount; }
    public void setTargetAmount(Double targetAmount) { this.targetAmount = targetAmount; }

    public Double getCurrentAmount() { return currentAmount; }
    public void setCurrentAmount(Double currentAmount) { this.currentAmount = currentAmount; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}
