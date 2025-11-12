# Android 应用构建指南

## 准备工作

在开始构建之前，请确保您已安装以下工具：

1. **Java Development Kit (JDK)**
   - 推荐版本：JDK 11 或更高
   - 验证：`java -version` 和 `javac -version`

2. **Android Studio**
   - 下载地址：https://developer.android.com/studio
   - 安装时确保选择所有推荐组件

3. **Android SDK**
   - 通过Android Studio SDK Manager安装
   - 必需API级别：33 (Android 13)
   - 构建工具版本：33.0.0 或更高

## 环境变量配置

请确保以下环境变量已正确配置：

```bash
# Windows - 在系统环境变量中设置
JAVA_HOME=C:\Program Files\Java\jdk-11.0.x
ANDROID_HOME=C:\Users\您的用户名\AppData\Local\Android\Sdk
PATH=%PATH%;%ANDROID_HOME%\platform-tools;%ANDROID_HOME%\tools;%ANDROID_HOME%\tools\bin
```

## 构建步骤

### 方法一：使用Android Studio（推荐）

1. 打开Android Studio
2. 点击 "Open an Existing Project"
3. 选择项目中的 `android` 目录
4. 等待Gradle同步完成（首次可能需要下载依赖，时间较长）
5. 确保项目没有错误（检查底部状态栏）
6. 点击 "Build" > "Make Project" (Ctrl+F9) 编译项目
7. 点击 "Build" > "Build Bundle(s) / APK(s)" > "Build APK(s)"
8. 构建成功后，APK文件将位于 `android/app/build/outputs/apk/debug/` 目录

### 方法二：使用命令行

在项目根目录执行以下命令：

```bash
# 进入Android目录
cd android

# 确保gradle-wrapper.properties中的Gradle版本可用
# 执行构建
gradlew assembleDebug
```

## 运行到设备

### 连接实体设备

1. 在Android设备上启用开发者选项：
   - 进入设置 > 关于手机 > 版本号（连续点击7次）
   - 返回设置 > 系统 > 开发者选项 > 启用USB调试

2. 使用USB线连接设备到电脑
3. 在Android Studio中点击 "Run" > "Run 'app'"
4. 选择连接的设备，点击 "OK"

### 使用模拟器

1. 在Android Studio中点击 "AVD Manager"（工具栏中的手机图标）
2. 点击 "Create Virtual Device..."
3. 选择一个设备定义（推荐：Pixel 3或更高）
4. 选择一个系统镜像（推荐：API 33，x86_64）
5. 完成配置并启动模拟器
6. 点击 "Run" > "Run 'app'" 运行应用

## 构建问题排查

### 常见错误及解决方案

1. **Gradle同步失败**
   - 检查网络连接（可能需要VPN）
   - 尝试在Android Studio中点击 "File" > "Invalidate Caches / Restart..."

2. **SDK版本错误**
   - 打开SDK Manager确保安装了所需的API级别
   - 检查 `build.gradle` 文件中的 `compileSdk` 和 `targetSdk` 设置

3. **内存不足**
   - 修改 `gradle.properties` 中的 `org.gradle.jvmargs` 增加内存分配
   - 例如：`org.gradle.jvmargs=-Xmx4096m -Dfile.encoding=UTF-8`

4. **签名问题**
   - 调试版本使用默认的调试签名，无需额外配置
   - 发布版本需要配置签名密钥（请参考Android官方文档）

## 验证构建结果

构建成功后，您可以：

1. 检查APK文件是否生成在正确位置
2. 安装APK到设备并验证应用功能
3. 检查应用权限和行为是否符合预期

## 性能优化建议

1. 发布构建时启用ProGuard混淆：
   - 在 `build.gradle` 中将 `minifyEnabled` 设置为 `true`

2. 使用Android App Bundle格式（推荐用于发布）：
   - 在Android Studio中选择 "Build Bundle(s) / APK(s)" > "Build Bundle(s)"

3. 针对不同CPU架构优化：
   - 在 `build.gradle` 中配置 `ndk.abiFilters`

## 测试清单

构建完成后，请验证以下功能：

- [ ] 应用可以正常启动
- [ ] 待办事项可以添加、删除和标记完成
- [ ] 过滤功能正常工作
- [ ] 数据可以正确保存和读取
- [ ] 触摸操作（点击、长按、滑动）响应正常
- [ ] 在不同屏幕尺寸上布局正常
- [ ] 应用在后台运行时数据不丢失