# NetClash UI 迁移进度与上下文交接

> 更新时间：2026-12-19  
> 分支：`feat/compose-ui`  
> 当前 HEAD：`b914b719 feat(ui): 完成首页、代理、配置与设置主页迁移`

## 1. Git 状态

- 当前分支比 `origin/feat/compose-ui` 领先 3 个提交。
- 最近提交：
  - `bdd8b600 feat(ui): 按 Telegram 风格重做主题、组件与导航`
  - `b914b719 feat(ui): 完成首页、代理、配置与设置主页迁移`
- 工作区当前有尚未提交的日志页与分应用代理页迁移：
  - `AccessControlActivity.kt`
  - `LogsActivity.kt`
  - `HubRow.kt`
  - `ui/access/AccessControlScreen.kt`
  - `ui/access/AccessControlViewModel.kt`
  - `ui/logs/LogsScreen.kt`
  - `ui/logs/LogsViewModel.kt`
  - `values/strings.xml`
  - `drawable/ic_close.xml`
  - `drawable/ic_delete.xml`
  - `drawable/ic_search.xml`
- 同时有未提交的文档改动：
  - `docs/ui-migration-progress.md`（本文件，新增）
  - `docs/ui-design-spec.md`（顶部增加进度文档链接）

## 2. 已提交完成内容

### 2.1 主题与共享组件

- Telegram-inspired 浅色/暗色配色。
- 语义色入口：`NetClashColors`、`NetClashPalette`。
- 产品字阶、间距、圆角、尺寸 Token。
- 白色 `16dp` 圆角卡片与卡片内蓝色分组标题。
- `SettingRow`、`SwitchRow`、自定义 `NetClashSwitch`。
- 行分隔线策略与 `SettingDivider`。
- `NetClashTopBar`：居中标题、白色圆形返回按钮、右侧操作胶囊。
- `FloatingSurface`：顶栏与底栏共用高光描边和柔和阴影。
- 自适应底部导航：`55.5dp` 高、最大 `329dp` 宽，选中胶囊宽度随标签自适应。
- `HubRow`：`28dp` 彩色功能图标、标题、说明、可选尾部控件。
- `NetClashDropdownMenu`：圆角、描边、柔和阴影的统一浮层菜单。

### 2.2 页面

- 首页
  - “连接状态”卡片
  - 当前配置与引导文案
  - “流量”摘要卡片
- 代理页
  - 代理模式分段卡
  - 策略组圆角下拉菜单
  - 节点标准单列
  - 手机双列、宽屏多列的紧凑网格
  - 紧凑节点块、延迟右上角对齐、无有效延迟时隐藏徽标
  - 视图偏好通过 `UiStore.proxyCompactNodes` 持久化
  - 卡片内滚动与底部渐隐提示
- 配置页
  - 配置分组卡片
  - 当前配置蓝色标题与“当前”徽标
  - URL/文件/外部类型图标
  - 独立的“导入配置”操作卡
  - 空状态
- 设置主页
  - 彩色 `28dp` HubRow 功能入口
  - 主题、VPN、网络与 TUN、覆写、内核功能、分应用代理、日志
  - VPN 使用自定义 Switch
- 设置子页
  - 网络与 TUN
  - 覆写设置
  - 内核功能
  - 已复用新卡片、设置行、开关、分隔线和顶栏
- 共享滚动效果
  - 页面滚动内容可进入顶栏下方
  - 顶栏使用半透明底色 + `16dp` 渐隐
  - 底部悬浮导航后方使用 `24dp` 渐隐遮罩

## 3. 已完成但尚未提交

### 3.1 日志页

- `LogsActivity` 已改为 Compose Activity。
- 新增 `ui/logs/LogsScreen.kt`、`LogsViewModel.kt`。
- 支持：
  - 开始实时日志
  - 历史日志列表
  - 无日志空状态
  - 删除全部日志确认
  - 返回页面时刷新列表
- 打开历史文件和开始实时日志仍进入旧 `LogcatActivity`。

### 3.2 分应用代理页

- `AccessControlActivity` 已改为 Compose Activity。
- 新增 `ui/access/AccessControlScreen.kt`、`AccessControlViewModel.kt`。
- 支持：
  - 应用列表、图标、名称和包名
  - 应用选择勾选
  - 应用名/包名实时搜索
  - 全选、清除、反选
  - 系统应用开关
  - 反转顺序
  - 按名称/包名/安装时间/更新时间排序
  - 剪贴板导入导出
  - 离开页面时保存选择
  - 服务运行时，选择变化后沿用原逻辑重启服务
- 当前设备实测加载 106 个应用，列表、搜索和菜单均已打开验证。
- 为避免修改用户真实选择，没有实际切换任何应用项。

### 3.3 其他未提交改动

- `HubRow` 增加可选 `titleColor`。
- 新增 `ic_close.xml`、`ic_delete.xml`、`ic_search.xml`。
- 新增日志页和分应用代理页文案。

## 4. 设备与验证状态

- 已连接 ADB 设备：`V2408A`（序列号 `10AF1N17CX0048U`），Android 17，分辨率 `1440×3168`，`560 dpi`（`1dp ≈ 3.5px`）。
- 应用包名：`com.netscope.clash`。
- 安装 APK：
  - 包名随 `local.properties` 使用 `com.netscope.clash`
  - 架构：`arm64-v8a`
  - 路径：`app/build/outputs/apk/alpha/debug/cmfa-2.11.38-alpha-arm64-v8a-debug.apk`
- 最近构建结果：
  - `:app:compileAlphaDebugKotlin` 成功
  - `:app:packageAlphaDebug` 成功
  - ADB 安装成功
- 交接时前台页面：系统“开发者选项”设置页；上一次应用内验证页面为分应用代理（应用列表已加载，搜索框与菜单已关闭）。
- 当前服务未保持连接；需要验证代理节点时，在首页点击“连接”即可。
- 设备中存在用户添加的真实配置；只用于 UI 效果验证，不读取或记录配置内容和节点详情。

## 5. 常用命令

```powershell
# 编译 Kotlin
.\gradlew.bat :app:compileAlphaDebugKotlin --console=plain

# 打包
.\gradlew.bat :app:packageAlphaDebug --console=plain

# 安装
adb install -r "D:\Dev\ClashMetaForAndroid\app\build\outputs\apk\alpha\debug\cmfa-2.11.38-alpha-arm64-v8a-debug.apk"

# 启动
adb shell monkey -p com.netscope.clash -c android.intent.category.LAUNCHER 1
```

## 6. 剩余工作

### 6.1 旧 View/XML 页面迁移

- `LogcatActivity`：日志详情与实时日志页
- `FilesActivity`：文件管理
- `HelpActivity`：帮助
- `ProvidersActivity`：Provider 管理
- `PropertiesActivity` / `NewProfileActivity`：配置属性与新建配置
- `AppSettingsActivity`：应用设置
- `ApkBrokenActivity`、`AppCrashedActivity`：异常页面
- `ExternalControlActivity`、旧 `MainActivity`：外部控制兼容入口，可最后评估是否保留

### 6.2 现有 Compose 页面待打磨

- 配置页、设置页相关 `AlertDialog`、`OutlinedTextField` 仍是 Material 默认样式，可统一成 Telegram 风格。
- `AccessControlViewModel` 首次加载会为 106 个应用同步读取图标，实测约数秒，可评估并发加载或懒加载优化。
- 分应用代理的剪贴板导入导出和选择后服务重启逻辑尚未在设备上做实际修改测试。

### 6.3 最终验收与清理

- 暗色模式专项检查
- RTL 专项检查
- 大字体与 TalkBack 专项检查
- Medium / Expanded 宽屏 Rail 专项检查
- 清理不再使用的 `design` 页面、布局、适配器和资源

## 7. 推荐下一步

1. 验收并提交当前的日志页 + 分应用代理页改动。
2. 优先迁移 `LogcatActivity`，因为新的日志页已经直接进入它。
3. 再迁移 `FilesActivity`、`HelpActivity`、`ProvidersActivity` 等独立旧页面。
4. 最后做弹窗风格统一、响应式/无障碍专项和旧资源清理。

## 8. 协作约定

- 每次只做一个小步骤，完成后停下来给用户验收。
- 视觉判断优先参考 Telegram Android 实测，而不是仅凭猜测。
- 可以用 ADB 打开 Telegram 分身或 NetClash 真实配置验证效果。
- 不读取、不记录用户的配置内容、账号或联系人信息。
- 临时截图和 UI 转储只放在系统临时目录，并在完成后删除。
- 规范细节以 `docs/ui-design-spec.md` 为准。
