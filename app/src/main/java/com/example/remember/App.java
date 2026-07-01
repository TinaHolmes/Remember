package com.example.remember;

import android.app.Application;
import com.example.remember.utils.SPUtil;
import com.example.remember.utils.SessionManager;
import cn.bmob.v3.Bmob;

public class App extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        
        // 1. 初始化 Bmob (请去 bmob.cn 注册并替换这里的 Application ID)
        // 这个 ID 在 Bmob 控制台 -> 设置 -> 应用密钥 -> Application ID
        Bmob.initialize(this, "64ae4f94accdc7bb640755cf434f8541");

        // 2. 初始化本地工具类
        SPUtil.init(this);
        SessionManager.getInstance(this);
    }
}