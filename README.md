<<<<<<< HEAD
# To-Do List 应用

一个简单易用的待办事项应用，支持Web和Android平台。

## 功能特点

- ✅ 添加新的待办事项
- ✅ 删除待办事项
- ✅ 标记待办事项为已完成/未完成
- ✅ 过滤功能（全部/进行中/已完成）
- ✅ 待办事项数量统计
- ✅ 清除已完成的待办事项
- ✅ 本地存储数据持久化
- ✅ 响应式设计，支持各种设备
- ✅ 移动设备触摸优化（长按、滑动手势）
- ✅ 流畅的动画效果

## 项目结构

```
To_Do_list/
├── android/            # Android项目目录
├── index.html         # Web应用主页面
├── style.css          # 样式文件
├── script.js          # JavaScript代码
├── package.json       # 项目配置
├── capacitor.config.json # Capacitor配置
└── README.md          # 项目说明文档
```

## Web版本运行

直接在浏览器中打开 `index.html` 文件即可运行Web版本。

或者使用任何静态服务器：

```bash
# 使用Python
python -m http.server 8000

# 然后在浏览器中访问 http://localhost:8000
```

## Android版本构建指南

### 前置条件

1. 安装 Java Development Kit (JDK) 11 或更高版本
2. 安装 Android Studio
3. 安装 Android SDK（API级别 33）
4. 配置环境变量 `JAVA_HOME` 和 `ANDROID_HOME`

### 构建步骤

1. 使用Android Studio打开 `android` 目录
2. 等待Gradle同步完成
3. 点击 "Build" > "Make Project" 编译项目
4. 点击 "Build" > "Build Bundle(s) / APK(s)" > "Build APK(s)"
5. 构建完成后，可以在 `android/app/build/outputs/apk/debug/` 目录找到APK文件

### 运行到设备

1. 连接Android设备（确保已启用开发者选项和USB调试）
2. 在Android Studio中点击 "Run" > "Run 'app'"
3. 选择目标设备，点击 "OK"

## 技术栈

- **Web前端**: HTML5, CSS3, JavaScript (ES6+)
- **移动平台**: Capacitor 5
- **Android开发**: Java, Android SDK
- **存储**: localStorage (Web), Capacitor Storage API (Android)

## 移动优化亮点

1. **触摸事件优化**：使用 `touchstart` 代替 `click`，提供更快的响应速度
2. **长按操作**：删除操作需要长按确认，防止误操作
3. **滑动手势**：支持向左滑动显示删除按钮
4. **安全区域适配**：支持刘海屏和底部导航条区域
5. **阻止橡皮筋效果**：提供更原生的滚动体验
6. **触摸区域优化**：增大按钮点击区域至44x44dp

## 注意事项

1. Android版本需要Android 5.0 (API 21) 或更高版本
2. Web版本在现代浏览器中均可正常运行
3. 数据存储在设备本地，卸载应用会丢失数据

## 未来改进计划

1. 添加云同步功能
2. 实现待办事项分类和标签
3. 添加重复任务和提醒功能
4. 改进UI主题，支持深色模式
5. 添加数据分析和统计功能

## 许可证

本项目采用 MIT 许可证 - 详情请查看 LICENSE 文件
