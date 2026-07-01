package com.example.remember.models;

import cn.bmob.v3.BmobObject;
import java.io.Serializable;

public class Record extends BmobObject implements Serializable {
    private long id; // 增加本地 ID 兼容
    private String userId; // 增加本地用户 ID 兼容
    private String type; // "income" 或 "expense"
    private Double amount;
    private String category;
    private String note;
    private String date;
    private User user; // 关联 Bmob 中的用户对象
    private Long consumeTime; 

    public static final String[] INCOME_CATEGORIES = {"工资", "红包", "兼职", "理财", "其他"};
    public static final String[] EXPENSE_CATEGORIES = {"餐饮", "交通", "购物", "娱乐", "医疗", "教育", "其他"};

    public Record() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public boolean isExpense() {
        return "expense".equals(type);
    }

    public boolean isIncome() {
        return "income".equals(type);
    }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Long getConsumeTime() { return consumeTime; }
    public void setConsumeTime(Long consumeTime) { this.consumeTime = consumeTime; }
}