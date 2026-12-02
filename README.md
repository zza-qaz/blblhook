# BLTH Hook —— LSPosed 模块骨架

对 B 站（`tv.danmaku.bili`）生效的自用 Xposed 模块，第一阶段只做一件事：
**证明模块成功进入 App 进程并打印日志**。业务逻辑从这里往后一条一条加。

## 一、手机上怎么编译出 APK

手机上没有 Android Studio，走 GitHub Actions 云端编译：

1. 在 GitHub 上新建一个**空仓库**（Public 或 Private 都行，Private 的 Actions 额度也够用）
2. 把本目录里的全部文件上传进去（网页版拖拽上传即可，注意 `.github/workflows/build.yml` 的路径要保留）
3. 打开仓库 → `Actions` → 左边选 `build-apk` → 右边 `Run workflow` → 确认
4. 等 2～4 分钟，日志里出现绿色对勾后，进这次运行的页面底部
5. 下载 **Artifacts** 里的 `BLTHHook-debug-apk`，解压得到 `app-debug.apk`

> 每次改完代码，重新 `Run workflow` 就行。也可以直接 `git push`，会按 `paths` 触发自动编译。

## 二、装到手机上

1. 装 `app-debug.apk`（LSPosed 管理器里能看到它，说明识别成功）
2. LSPosed → 模块 → 启用「BLTH Hook」
3. LSPosed → 作用域 → **只勾选「哔哩哔哩」**（`tv.danmaku.bili`）
4. 强制停止 B 站，重新打开

## 三、验证模块是否生效

两种看日志的方式，任选一种：

- **LSPosed 管理器 → 日志**，筛关键字 `BLTH-HOOK`
- 或者用 adb / Termux：`logcat -s BLTH-HOOK`

预期能看到：

```
BLTH-HOOK 注入成功 pkg=tv.danmaku.bili proc=tv.danmaku.bili pid=xxxxx
BLTH-HOOK Application.onCreate 已触发，模块链路正常
BLTH-HOOK LiveTaskHook.install() 被调用，等待接入业务逻辑
```

看到这三行，说明**模块、签名、作用域、注入链路全部正常**，可以开始加功能了。

## 四、后续开发的现实预期

| 功能 | 难度 | 说明 |
|---|---|---|
| 直播页进入点 | ★★ | 找到 Activity/Fragment 入口，拿到 Context |
| 每日签到/领奖 | ★★★ | hook 领取方法比自动点 UI 稳得多 |
| 观看时长上报 | ★★★★★ | 需要先抓包定位接口，再找对应 Java 方法 |
| 点赞/发弹幕 | ★★★★★ | 同上，而且容易触发频控 |
| 定时调度 | ★★ | Handler/AlarmManager 即可 |

几个必须知道的事实：

- B 站每次大版本更新，混淆类名/方法名都会变，**模块会失效**，这是这类模块的固有成本
- 优先用"特征定位"（字符串常量、方法签名、注解）而不是写死类名，能多扛几个版本
- 每条 Hook 都包在 `try/catch` 里，一条失败不影响其他条
- 自动点赞/投币/发弹幕属于账号自动化操作，风控和封号风险自担，建议先拿小号验证

## 五、目录结构

```
BLTHHook/
├─ app/
│  ├─ build.gradle
│  └─ src/main/
│     ├─ AndroidManifest.xml      # xposedmodule 元数据在这里
│     ├─ assets/xposed_init       # 入口类声明
│     └─ java/com/blth/module/
│        ├─ MainHook.java         # 入口 + 探针
│        └─ LiveTaskHook.java     # 业务落点（空壳）
├─ .github/workflows/build.yml    # 云端编译
├─ settings.gradle
├─ build.gradle
└─ gradle.properties
```
