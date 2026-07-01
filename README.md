# 记一笔 (Remember)

> 📱 你的专属记账与日记助手 — 记录每一笔，记住每一天

**记一笔**是一款集记账、日记、统计分析和休闲游戏于一体的 Android 应用。简洁美观的界面设计，帮你轻松管理日常收支，记录生活点滴。

---

## ✨ 主要功能

### 💰 记账管理
- **收支记录**：快速添加收入/支出，支持多种分类（餐饮、交通、娱乐、购物、工资、红包等）
- **分类标签**：直观的图标和颜色区分，一目了然
- **备注说明**：每笔记录支持添加备注信息

### 📊 数据统计
- **图表可视化**：饼图、柱状图展示收支构成与趋势
- **多维度筛选**：支持按日/按月切换统计视图
- **收支概览**：首页展示总收入、总支出和结余

### 📔 日记本
- **日常记录**：写日记记录心情与生活
- **心情 & 天气**：每篇日记可标注心情（😊开心/😐一般/😢难过）和天气（☀️晴/⛅多云/🌧️雨）
- **日记列表**：按日期排列，方便回顾

### 👤 个人中心
- **用户系统**：注册/登录，支持修改密码和昵称
- **头像管理**：自定义头像上传
- **缓存清理**：一键清理应用缓存

### 🎮 迷宫小游戏
- **休闲娱乐**：内置 Hilbert 迷宫生成算法，滑动控制小人找到出口
- **计时挑战**：记录通关用时，挑战自我

### 🤖 AI 智能分析
- 集成 **DeepSeek API**，智能分析消费习惯，提供理财建议

---

## 🛠️ 技术栈

| 技术 | 说明 |
|------|------|
| **语言** | Java + Kotlin |
| **最低 SDK** | Android 7.0 (API 24) |
| **目标 SDK** | Android 14 (API 34) |
| **架构** | Fragment + Activity |
| **数据库** | SQLite (本地) + Bmob Cloud (后端) |
| **图表** | MPAndroidChart |
| **图片加载** | Glide |
| **网络请求** | OkHttp |
| **AI 接口** | DeepSeek API |
| **构建工具** | Gradle (Kotlin DSL) |

---

## 📁 项目结构

```
Diary App/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/remember/
│   │   │   ├── adapters/          # RecyclerView 适配器
│   │   │   ├── database/          # SQLite 数据库管理
│   │   │   ├── fragments/         # Fragment 页面
│   │   │   ├── models/            # 数据模型 (Record, Diary, User)
│   │   │   ├── network/           # 网络服务 (DeepSeek API)
│   │   │   ├── utils/             # 工具类 (Session, Avatar, Theme)
│   │   │   ├── views/             # 自定义 View (MazeView)
│   │   │   └── *.java             # Activity 入口
│   │   ├── res/                   # 资源文件
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

---

## 🚀 快速开始

### 环境要求
- Android Studio Hedgehog (2023.1.1) 或更高版本
- JDK 17+
- Gradle 8.x
- Android SDK 34

### 运行步骤

1. **克隆仓库**
   ```bash
   git clone https://github.com/你的用户名/Remember.git
   ```

2. **用 Android Studio 打开项目**
   - File → Open → 选择项目根目录

3. **同步 Gradle**
   - Android Studio 会自动提示同步，点击 "Sync Now"

4. **运行应用**
   - 连接 Android 设备或启动模拟器
   - 点击 Run ▶️

### 配置说明

- **Bmob 后端**：在 `Bmob` 控制台创建应用，替换 `Application ID`
- **DeepSeek API**：在 [DeepSeek 开放平台](https://platform.deepseek.com) 获取 API Key，替换 `DeepSeekService.java` 中的 `API_KEY`

---

## 📸 功能截图

| 首页统计 | 记账页面 | 日记列表 |
<img width="484" height="930" alt="2b761b3fe6f72fb26f6a34d51fc7b463" src="https://github.com/user-attachments/assets/cc3af418-0175-4c7a-a6e4-0653f16d3a5a" />

|:---:|:---:|:---:|
| 收支概览 | 添加记录 | 日记浏览 |
<img width="720" height="1242" alt="a7e927f4c049657bc95d5132435f06da" src="https://github.com/user-attachments/assets/7b1c1053-f8cf-4ded-81be-c06cde859bcf" />
<img width="1179" height="1174" alt="image" src="https://github.com/user-attachments/assets/90d39c0e-8d78-43c2-afdf-5094a7dd9aec" />

| 数据图表 | 个人中心 | 迷宫游戏 |
|:---:|:---:|:---:|
| 统计图表 | 用户设置 | 迷宫挑战 |
<img width="571" height="1090" alt="c94725081eee581b68ae26f5f5c685ae" src="https://github.com/user-attachments/assets/956430b5-73bb-45eb-aa10-098af8980176" />



---

## 📄 开源协议

本项目仅供学习交流使用。

---

## 👩‍💻 作者

**Tina Holmes**

---

*记录每一笔，记住每一天 ✨*
