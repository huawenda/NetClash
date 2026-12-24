# AGENTS.md

面向后续 AI 协作者的 NetClash 项目开发约定。动手前先读完本文件，再按任务查阅 `docs/`。

## 项目概览

- **NetClash**：基于 [ClashMetaForAndroid](https://github.com/MetaCubeX/ClashMetaForAndroid)（mihomo / Clash.Meta 内核）二次开发的 Android 客户端，使用 **Jetpack Compose + Material 3 Expressive** 重做全部 UI。
- 分支：长期在 `feat/compose-ui` 开发；`main` 已与 `feat/compose-ui` 同步（含 31 个 UI 提交与 README 重写，2026-12-21）。
- 应用信息：应用名 `NetClash`，包名 `com.netscope.clash`，`versionName = 2.11.38`，`versionCode = 211038`；`minSdk 21` / `targetSdk 35`；JDK 21；Kotlin 2.1.0、AGP 8.8.0、Compose 1.9.0、Material3 1.4.0、KSP。
- Git remote：`origin` = `https://github.com/huawenda/NetClash`（私有仓库），`upstream` = `MetaCubeX/ClashMetaForAndroid`。
- 模块：`app`（Compose UI + Activity 入口 `ComposeMainActivity`）、`service`（VpnService / TUN / `ClashManager` / kaidl IPC）、`core`（Kotlin bridge + `foss/golang/clash` mihomo + C/JNI `src/main/cpp/main.c`）、`common`、`design`、`hideapi`。
- 入口页面：`app/src/main/java/com/github/kr328/clash/ui/NetClashApp.kt`（底部导航壳）；各页面位于 `ui/{home,proxy,profiles,settings,connections,logs,files,properties,access,appsettings,newprofile,providers,help,crash}`；共享组件在 `ui/components/`，主题在 `ui/theme/`。

## 常用命令

```bash
# Debug 构建（离线即可）
./gradlew :app:assembleAlphaDebug --offline
# 产物：app/build/outputs/apk/alpha/debug/cmfa-2.11.38-alpha-arm64-v8a-debug.apk

# 真机安装（设备 10AF1N17CX0048U / V2408A，411dp 宽）
adb -s 10AF1N17CX0048U install -r app/build/outputs/apk/alpha/debug/cmfa-2.11.38-alpha-arm64-v8a-debug.apk

# Release 构建（首次/清理后需联网，约 6 分钟；首次会下载 lint-gradle 并为 4 ABI 交叉编译 Go）
./gradlew :app:assembleAlphaRelease
# 产物目录：app/build/outputs/apk/alpha/release/
```

**构建坑（已踩）**
- 不要加 `-Pandroid.injected.build.abi=...` —— 不会刷新 `outputs` 里的 APK，装到的还是旧包（2026-12-20）。
- `assembleAlphaRelease --offline` 会失败：缺 `com.android.tools.lint:lint-gradle:31.8.0`；release 构建必须联网。
- Release 无 `signing.properties` 时会回退 Android Debug 签名；仓库里的 `release.keystore` 密码未知，不要猜。**签名说明必须如实写进 Release notes**。
- `local.properties`：`sdk.dir=D:\Android\Sdk`、`custom.application.id=com.netscope.clash`、`remove.suffix=true`。
- Windows Git Bash 下 `adb push` 含中文/盘符路径时用 `MSYS_NO_PATHCONV=1`。
- 每次构建后直接 `adb install -r` 到 `10AF1N17CX0048U` 再汇报（用户 2026-12-20 指令）；除非当轮另有要求，安装后不要自己截图，用户自行验收。若 `adb install` 无明显输出且耗时，先用 `dumpsys package com.netscope.clash | grep lastUpdateTime` 核对是否已装上，不要反复重试或长输出阻塞。

**网络与代理（强制）**
- 开发机的真实出网代理是 **`http://127.0.0.1:7897`**（本机 Clash / 梯子）。下载 GitHub 资源（`gh release download`、`gh api`、release 附件、geo 数据等）、pip 包时必须显式走代理：
  - `curl --proxy http://127.0.0.1:7897 -L -o <file> <url>`
  - `HTTPS_PROXY=http://127.0.0.1:7897 HTTP_PROXY=http://127.0.0.1:7897 gh release download ...`
  - pip：`pip install --proxy http://127.0.0.1:7897 --index-url https://pypi.org/simple <pkg>`
- **不要用 `127.0.0.1:53734`**：那是 WorkBuddy 沙盒内部端口，不是出网代理；清华 pip 镜像源在本机索引异常，统一走官方源 + 代理。
- GitHub 直连经常超时 / 中途断流且**不报错地截断文件**。2026-12-21 踩坑：`app:downloadGeoFiles` 每次 `assemble` 都直接 `URL.openStream()` 覆盖 `app/src/main/assets/*`，一次未走代理把 `geoip.metadb` 截断成 1.1MB（正常约 8.5MB）；安装后内核报 `rules[...] [GEOIP,cn,🎯 Direct] error: can't download MMDB: ... EOF`，`TunService` 立即退出，表现为「无法连接、代理页为空、实时连接为空」。现已改为：已有正常大小文件跳过下载、下载先写 `.tmp` 并校验 `Content-Length`/体积再原子替换。
- 若需重新下载 geo 资源，先经代理拉到 `app/src/main/assets/` 并校验大小（当前：`geoip.metadb` 8,537,284 / `geosite.dat` 4,377,990 / `ASN.mmdb` 9,112,934 / `BundleMRS.7z` 9,701,328 字节；分别来自 `geoip.metadb`、`geosite.dat`、`GeoLite2-ASN.mmdb`、`BundleMRS.7z`）。**不要在无代理/网络不稳时重新触发 `downloadGeoFiles`**。
- 注意区分：`127.0.0.1:7897` 是**开发机**出网代理；Android App 内延迟探测 / 公网出口走的是 Clash 内核本地 HTTP 代理（`ServiceStore.httpProxyHost/httpProxyPort`，每次连接随机端口），两者无关。

## Release 发布规则（2026-12-21 起）

- **只构建并上传 `cmfa-2.11.38-alpha-arm64-v8a-release.apk`（arm64-v8a 单 ABI release）**，不再附带 `armeabi-v7a` / `x86` / `x86_64` / `universal`。`v2.11.38-ui` 上的 5 个附件是旧规则产物。
- 发布前必须有明确指令；流程：`gh release create <tag> -R huawenda/NetClash --title ... --notes-file ... <arm64 release apk>`，随后 `gh release view` 校验附件。
- 版本 tag 沿用 `v<versionName>-ui` 形式（首个为 `v2.11.38-ui`）。发布说明包含：亮点列表、安装包表（实际只列 arm64）、包名/版本/系统要求、**测试签名说明**、已知限制。
- GitHub 主页 = `main` 的 `README.md`。`main` 与 `feat/compose-ui` 应保持同步；改 README 时两分支一起快进推送。
- 仓库主页描述：`NetClash - Clash Meta for Android 二次开发（Compose / Material 3 Expressive UI）`；topics：`android`、`clash`、`jetpack-compose`、`kotlin`、`material3`、`mihomo`。

## Git 规则（严格）

- **没有明确说「提交」就不 `git commit`；没有明确说「推送」就不 `git push`。** 改完留在工作区汇报即可。
- 用户说「提交 推送」才一次完成 `git add -A` → `commit` → `push`，不再逐次确认；分开说就只做对应的动作；延续性指令只授权当次。
- 不提交本地工具产物：`.workbuddy/`、`.miora`、`$null`、临时日志/脚本等。`.workbuddy/memory/` 是项目记忆，**不得删除 `.workbuddy` 目录**。
- 不轻易 `--amend`、`reset --hard`、强推。

## 测试边界

- 常规测试无需申请：编译、`assembleAlphaDebug`、已有校验脚本、单元测试。
- 实机 / 端到端操作（拉起界面、模拟点击、截图验收、自动化链路）默认需先获授权；用户报告具体 bug 的「定位→修复→验证」闭环内可自由用 adb/截图等一次性验证，但不扩展范围。
- 不自行安装测试工具（playwright、puppeteer 等）。用户说「已生效/无异常」的不要再重复验证。
- 实测优先：关键数据（文件大小、版本、像素）要实时读设备/文件，不凭记忆报数；能用用户一眼确认的系统级外观，直接告诉用户看哪里，不要反复换探针兜圈子。

## UI / 设计约定

- **视觉以 `docs/ui-design-spec.md` 为唯一规范来源**；动效方案见 `docs/ui-motion-spec.md`（阶段 0–5 已落地，**阶段 6 暂缓**待评审）；迁移进度见 `docs/ui-migration-progress.md`。改 UI 同步更新规范。
- 设计语言：Telegram-inspired 但**不复制 Telegram 品牌/Logo/专有素材**；内容放卡片里、层级靠留白；一页一个主色；图标使用**真实品牌图标**（矢量 drawable），不要随意替换/删图标槽。
- Token：`NetClashPalette` / `LocalIsDarkTheme`（`theme/Color.kt`、`Theme.kt`）；`NetClashSpacing`；`NetClashShapeTokens`（内容卡 `16dp`、hero 主卡/底部抽屉/对话框 `20dp`、工具图标 `9dp`、输入槽 `14dp` 为局部常量）；`NetClashDuration` / `NetClashEasing` / `LocalReducedMotion`（`theme/Motion.kt`）——减少动效时降级为淡入淡出或直接切换。
- 页面顶距：首内容从 `inner.calculateTopPadding() + NetClashSpacing.pageTop`（`0dp`）开始，标题到首内容约 `20dp`；不要在内容头部再额外加 `top = sm`（实时连接页 2026-12-20 踩坑）。
- 列表/内容刷新禁止整页闪烁；LazyColumn 实时刷新不要随便加 item key（锚定旧首项会跳/裁切），给列表 `clipToBounds()`。配置页切换用 `Crossfade/AnimatedContent` 内容过渡，不用全屏遮罩闪一下。
- **Miuix 迁移（miuix 分支）**：工具链已升级 Gradle 9.9.4 / AGP 9.5.3 / Kotlin 2.5.0 / KSP 2.3.15 / Compose 1.13.1 / compileSdk `android-37.2` / minSdk 24；`gradle.properties` 临时 `android.newDsl=false` + `android.builtInKotlin=false` 沿用旧 DSL 与外部 Kotlin 插件（AGP 10 前需迁移）。`NetClashTheme` 内嵌 `MiuixTheme`，将 NetClash 语义色映射到 Miuix `lightColorScheme/darkColorScheme`、`NetClashTypography` 映射到 `TextStyles`，两套主题共用同色同字阶。依赖 `top.yukonga.miuix.kmp:miuix-ui-android / miuix-preference-android / miuix-icons-symbol-android:0.9.5-rc06`（实验版，API 可能变）。
- **Miuix 组件映射**：`NetClashSwitch` → Miuix `Switch`；`SwitchRow` → `SwitchPreference`；`SettingRow` → `BasicComponent` / `ArrowPreference`；`NetClashBottomSheet` → `WindowBottomSheet`（关闭必须传 `onDismissRequest`，不可只传 `onDismissFinished`，否则返回/拖拽关闭后 Dialog 窗口残留拦截触摸）；`NetClashSnackbarHost` → `SnackbarHost` + Miuix `SnackbarHostState`（全应用 14 处 state 已切换）；弹窗/输入框/按钮/单选见下条。下拉菜单 `NetClashDropdownMenu` 保留自绘（Material3 `DropdownMenu` + 白底、`1 dp` 高光描边与 `10 dp` 柔和阴影）：Miuix `WindowListPopup` 无阴影且窗口宿主锚点/边界需大量补丁，强套会破坏浮层质感，勿再替换；顶栏动作胶囊 `NetClashTopBar` 复用 Miuix `FloatingToolbar`、返回按钮复用 Miuix `IconButton`；底部悬浮胶囊导航保留自绘，共用 Miuix 配色与字阶。`SettingsSection`、`NetClashCard` 与首页/配置 hero 主卡改用 Miuix `squircleSurface` / `squircleClip` 超椭圆圆角（16/20 dp），与 Miuix 弹窗/抽屉统一；进度条通过 `NetClashProgress.kt` 复用 Miuix `ProgressIndicator`。AGP 9 禁止在 Manifest 写 `android:extractNativeLibs`，压缩原生库需在 `build.gradle.kts` 设 `packagingOptions.jniLibs.useLegacyPackaging = true`（包体 89MB→47MB，否则 .so 64.6MB 未压缩）。
- **弹窗体系**（`ui/components/NetClashDialog.kt`）：
  - 统一使用 Miuix `WindowDialog` 底层图材质与动效（`DialogMotion.Default`，手机贴底、大屏居中），背景色显式指定 `surfaceCard` 以与内凹输入槽区分；Miuix 自动清除平台默认 dim，不再需要 `themes.xml` 的 `FloatingDialogWindowTheme` 覆写，也不要叠加自绘遮罩。
  - 标题由 `WindowDialog(title = ...)` 渲染，不再显示右上角关闭按钮；`NetClashDialogController` 退场延迟 `240ms` 等待 Miuix 约 `200ms` 退场动画完成。
  - 按钮复用 Miuix `TextButton` + `TextButtonColors`：主按钮实心 `accent` + 白字，中性取消实心浅灰 + 主色字，破坏性实心 `error` + 白字，胶囊整宽 `min 52dp`；禁用淡化。
  - 选项/操作行：平铺列表 + `1dp` 极细分隔线（左右 `20dp`）、行高 `56dp`；单选指示用 Miuix `RadioButton`（选中蓝色对勾）。选项/操作弹窗底部留整宽中性「取消」。
  - `NetClashTextField` 复用 Miuix `TextField`（`surfaceCanvas` 底、`accent` 聚焦描边、`error` 错误描边与说明，保留 label/placeholder/supportingText/isError 兼容参数）；用于所有弹窗表单。
- 弹窗按语义拆分：`NetClashOptionDialog` / `NetClashActionDialog` / `NetClashFormDialog` / `NetClashConfirmDialog` / `NetClashBusyDialog`；配置页忙碌弹窗仅在 `busy` 持续 >250ms 后才显示，避免快速切换闪遮罩。
- 连接卡顶部状态胶囊右侧可显示网络类型胶囊（Wi‑Fi / 移动网络，`HomeViewModel.networkTransport`）。

## 关键业务实现备忘

- **延迟检测**（`HomeViewModel.kt`）：四目标百度/腾讯/GitHub/Google；连接时走 Clash 本地 HTTP 代理（`ServiceStore.httpProxyHost/httpProxyPort`，应用侧 `Proxy.Type.HTTP`，避免应用流量绕过 VPN 拿直连 IP）。冷启动 `awaitLocalHttpProxy()` 必须校验端口 Socket 可达（旧端口残留会全部 `ConnectException` 不可达），最多等待约 10s；连接预热一轮后 `delay(500ms)` 跑正式轮发布结果；未连接自动检测只测百度/腾讯，手动全量。核心就绪轮询 `awaitClashReady()`（`queryProxyGroupNames` 成功）。
- **实时连接**（`ui/connections/ConnectionsScreen.kt` + `core/src/main/golang/native/tunnel/statistic.go`）：`Clash.queryConnections()` 经 mihomo `statistic.DefaultManager` 快照，字段 id/host/destination/port/network/uid/package/rule/chains/upload/download/start；app 每秒 `withClash` 轮询，未连接显示占位（普通权限无法枚举系统 socket）。分类 tab：全部 / 直连 / 代理；直连类分组 = `chains` 最外层去 emoji 后为 `DIRECT` 或 `Direct`（含自定义 `🎯 Direct` 组），其余归代理；分组卡片**不再支持折叠**；组内按开始时间降序、组间按组名升序（避免按流量排序每秒跳动）；副标题只显示应用名 · TCP/UDP · 最终出口节点（`chains.first()`，去掉 emoji；出口为 DIRECT 或单段直连链路时不显示）；协议筛选选中时省略协议项。Go 侧改动用 `app.QuerySocketUid` 查 uid 并按连接 id 缓存。
- **公网出口 / 延迟探测** 必须经本地 HTTP 代理，不要直连；`TunService` 始终启动 `TunModule.listenHttp()` 并将端口写入 `ServiceStore`。
- **Compose ↔ Go 新增查询链路**：Go (`core/src/main/golang/native/...`) → C JNI (`core/src/main/cpp/main.c`) → `Bridge.kt` → `Clash.kt` → `IClashManager.kt` / `ClashManager.kt`（kaidl）→ app。模型放 `core/src/main/java/com/github/kr328/clash/core/model/`（Parcelable + Serializable）。
- 主题/状态栏：`ComposeMainActivity` 用 `SideEffect` 按当前 `darkTheme` 设置 `isAppearanceLightStatusBars / isAppearanceLightNavigationBars = !darkTheme`，跟随 App 内强制主题切换。
- 配置切换：主卡 `ActiveProfileSwap`（按 uuid 判重，新内容淡入 + 8dp 上移，旧内容淡出）；行列表 `NetClashContentSwap` 交叉淡出；点击触发 `haptics.tick()`。`NetClashContentSwap` 有可选 `contentKey`。
- 图标/字符串：新增图标放 `app/src/main/res/drawable/*.xml`（矢量），字符串在 `app/src/main/res/values/strings.xml`（中文默认；`values-night` 仅主题资源）。

## 本地记忆

- 项目长期约定：`.workbuddy/memory/MEMORY.md`；每日工作日志：`.workbuddy/memory/YYYY-MM-DD.md`（追加写，不覆盖）。
- 重大改动 / 决策 / 用户新规则完成后追加日志；长期规则同步 `MEMORY.md`；本文件（`AGENTS.md`）作为对外可提交的长期协作约定，新规则也应补进来。
- 若用户明确要求「记住」项目外规则，再更新用户级记忆。

## 协作偏好

- 用中文、简洁直接、结构化（优先表格/清单），少客套。
- 先查代码/设备再回答，不凭印象；报结论给真实数据（版本时间、文件大小、像素、通过项）。
- 用户重视实测和亲自验收：UI 改动装到真机后等用户反馈，不要自称「效果已很好」。
