# NetClash UI 迁移进度与上下文交接

> 更新时间：2026-12-19  
> 分支：`feat/compose-ui`  
> 当前 HEAD：`feat(ui): 按 TG 实测收紧页标题到卡片间距`（最近一批，本提交）

## 1. Git 状态

- 当前分支比 `origin/feat/compose-ui` 领先 14 个提交，工作区干净。
- 最近提交：
  - `bdd8b600 feat(ui): 按 Telegram 风格重做主题、组件与导航`
  - `b914b719 feat(ui): 完成首页、代理、配置与设置主页迁移`
  - `1c9e1397 feat(ui): 迁移日志页与分应用代理页并补充交接文档`
  - `feat(ui): 迁移实时日志详情与文件管理页`
  - `feat(ui): 迁移帮助页与外部资源页`
  - `feat(ui): 迁移配置属性页`
  - `feat(ui): 迁移新建配置页与应用设置页`
  - `feat(ui): 迁移异常页`
  - `feat(ui): 统一兼容入口到 Compose 主界面`
  - `perf(ui): 优化分应用代理图标加载`
  - `feat(ui): 统一弹窗与输入框样式`
  - `refactor(ui): 清理旧 View 页面与 design 模块`
  - `feat(ui): 按 TG 实测收紧页标题到卡片间距`（最近一批）
- 已提交：日志列表页、分应用代理页、日志详情页、文件管理页、帮助页、外部资源页、配置属性页、新建配置页、应用设置页、异常页、兼容入口收口、分应用代理图标加载优化、弹窗与输入框样式统一、旧代码清理、页标题到卡片间距对齐。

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

## 3. 最近迁移批次（最近一批，已提交）

### 3.1 实时日志与日志详情页（`LogcatActivity`）

- `LogcatActivity` 已改为 Compose Activity，按 `Intent.fileName` 区分：
  - 无文件名：实时日志流；有文件名：历史日志详情。
- 新增 `ui/logs/LogcatScreen.kt`、`ui/logs/LogcatViewModel.kt`。
- 实时日志：
  - 启动并绑定 `LogcatService`，每 `500 ms` 拉取 `snapshot`
  - 消息卡片：等级（Debug/Info/Warning/Error 分色）、时间、等宽字体正文
  - 新日志追加时自动跟随底部；用户向上翻阅后不再强制滚动，回到底部后恢复跟随
  - 顶栏右侧“停止记录”按钮：停止服务、返回 `LogsActivity`
  - 系统返回键仅退出页面，不停止后台记录（与原行为一致）
- 日志详情：
  - `LogcatReader` 读取历史文件
  - 顶栏“删除”（二次确认，删除后返回列表）与“导出”（系统 `CreateDocument`，导出进度遮罩与完成提示）
  - 空状态与加载状态
- 通用：
  - 长按消息卡片复制日志并显示 Snackbar
  - 无效文件 Toast 提示并退出
  - 实时/详情标题分别为“实时日志”“日志详情”
- 设备验证均已通过：
  - 日志详情页读取历史文件正常，消息卡片与顶栏操作显示正常
  - 长按复制显示“已复制日志”
  - 删除确认弹窗正常（未实际确认删除）
  - 导出可正常拉起系统文件选择器（未写入文件）
  - 实时日志页显示消息；停止按钮可停止 `LogcatService` 并返回日志列表

### 3.2 文件管理页（`FilesActivity`）

- `FilesActivity` 已改为 Compose Activity，由 `Intent.uuid` 指定配置。
- 新增 `ui/files/FilesScreen.kt`、`ui/files/FilesViewModel.kt`。
- 支持：
  - 根目录列表：`config.yaml` 与 `providers`（外部资源文件列表）虚拟目录
  - `config.yaml` 为空时只显示该文件（沿用旧逻辑）
  - 进入子目录、顶栏标题显示当前目录名、返回键/返回按钮逐级返回
  - 文件行：类型图标、名称、大小与修改时间（每分钟刷新）、目录/文件区分
  - 文件下拉菜单：导入、导出、重命名、删除（按上下文条件显隐）
  - 根目录下 URL 类型配置（`configurationEditable = false`）不显示导入
  - 根目录不显示重命名/删除；空操作集合时隐藏“更多”按钮
  - 子目录顶栏“+”导入新文件
  - 重命名/新文件名对话框：`PatternFileName` 校验、错误提示、确定禁用
  - 删除二次确认对话框
  - 操作后刷新列表、Snackbar 提示、忙碌进度条
  - 点击文件以 VIEW 打开（沿用 DocumentsProvider grantPermissions）
- 设备验证：
  - 通过临时导出的调试方式进入文件管理页，验证根目录、空文件夹状态、进入目录、顶栏“+”（拉起 GetContent）
  - 验证根目录 URL 配置菜单仅显示“导出”
  - 临时在 `providers` 目录放置测试文件后验证四项目下拉菜单、重命名对话框、非法文件名校验与删除确认弹窗
  - 测试文件与临时目录已清理，`android:exported` 已还原为 `false`

### 3.3 子页面转场问题（已回退，不处理）

- 投屏验收时看到进入 `AccessControlActivity` / `LogsActivity` 有系统 Activity 转场（右侧滑入、圆角、黑角）。
- 真机验收无问题，确认为投屏验收方式导致；原先的 `BootstrapSubpageTheme` / 无窗口动画改动已全部回退，不再处理。

### 3.4 已提交批次（`1c9e1397`）

- 日志列表页 `LogsActivity`：开始实时日志、历史列表、空状态、删除全部确认。
- 分应用代理页 `AccessControlActivity`：应用列表、搜索、全选/清除/反选、系统应用、排序、反转、剪贴板导入导出、离开保存与重启服务逻辑。
- `HubRow` 增加可选 `titleColor`；新增 `ic_close`、`ic_delete`、`ic_search`。

### 3.5 帮助页与外部资源页（已提交）

- `HelpActivity` 已改写为 Compose Activity，新增 `ui/help/HelpScreen.kt`。
- 内容：帮助提示卡片（解析 `<strong>` 加粗）、文档链接分组（Clash Wiki、Clash Meta Wiki）、源代码分组（Clash Meta 核心、Clash Meta for Android）。
- 点击链接通过 `ACTION_VIEW` 打开；失败时显示 Snackbar。
- 设置页“关于”卡片新增“帮助与文档”HubRow 入口，方便从新 UI 直接进入。
- `ProvidersActivity` 已改写为 Compose Activity，新增 `ui/providers/ProvidersScreen.kt`、`ProvidersViewModel.kt`。
- 外部资源页内容：
  - `queryProviders().sorted()` 列表卡片：名称、类型（代理/规则 + HTTP/文件/内联/兼容）、更新时间
  - 单条更新按钮（更新中显示进度圈）、顶栏“更新全部”
  - Inline 类型隐藏时间和更新按钮
  - 空状态、失败 Snackbar、每分钟刷新“多久之前”
- 设置页“高级”卡片新增“外部资源”HubRow 入口（位于“内核功能”与“分应用代理”之间）。
- 新增 `ic_help`、`ic_swap_vert` 图标与相关文案。
- `:app:compileAlphaDebugKotlin` 通过，已打包并安装到设备，真机验收通过后提交。

### 3.6 配置属性页（已提交）

- `PropertiesActivity` 已改写为 Compose Activity，由 `Intent.uuid` 指定配置。
- 新增 `ui/properties/PropertiesScreen.kt`、`ui/properties/PropertiesViewModel.kt`。
- 配置页配置菜单新增“配置属性”入口（更新 / 编辑 / 配置属性 / 删除）。
- 页面内容：
  - 提示卡片：仅接受 Clash 配置文件（`<strong>` 加粗解析）
  - “基本属性”卡片：名称、URL、Age 私钥、自动更新
    - 名称：非空校验
    - URL：仅 URL 类型可编辑，http(s) 校验；File 类型禁用
    - Age 私钥：`Clash.veritySecretKeys` 校验，空值表示未设置
    - 自动更新：空 = 禁用，否则至少 15 分钟；File 类型禁用
  - “配置文件”卡片：浏览文件，进入 `FilesActivity`（pending 副本流程与原实现一致）
  - 保存：校验 → patch + commit（带状态进度遮罩）→ 成功后 `RESULT_OK` 退出
  - 返回：有未保存修改时弹出“退出而不保存”确认；处理中忽略返回
  - 离开时 `onCleared` 调用 `release(uuid)` 清理 pending 副本（与原行为一致）
- 共享组件抽取：`ui/components/StrongText.kt`（`buildStrongText`）与 `ui/components/TipsCard.kt`。
- 顺带修复：`FilesViewModel` 将基础目录的 `providers` 虚拟目录（无论物理目录是否存在）统一标记为文件夹，避免显示成 `0 Bytes · 20806 天前`。
- 设备验证：
  - 配置页菜单出现“配置属性”，可进入新页面
  - 页面展示提示卡、基本属性（名称/URL/Age 私钥/自动更新）与“浏览文件”
  - 名称对话框正常；点击“浏览文件”进入文件管理页，`providers` 现在正确显示为“文件夹”
  - 未实际保存修改，避免改动用户真实配置
- `:app:compileAlphaDebugKotlin` 通过，已安装设备并完成真机验收后提交。

### 3.7 新建配置页（已提交）

- `NewProfileActivity` 已改写为 Compose Activity，新增 `ui/newprofile/NewProfileScreen.kt`、`NewProfileViewModel.kt`。
- 配置页“添加配置”弹窗新增“更多导入方式”入口，进入新建配置页。
- 页面内容：
  - “内置方式”卡片：文件、URL、二维码（`HubRow` + 彩色图标）
  - “从其他应用导入”卡片：查询 `ACTION_PROVIDE_URL` 外部 Provider，展示应用图标/名称/描述，点击拉起对应 Activity，长按打开应用详情
  - 文件/URL：直接 `create(...)` → 进入 `PropertiesActivity`；Properties 返回 `RESULT_OK` 时结束新建页
  - 二维码：`ScanQRCode()` 扫码，成功则用 URL 创建配置并进入 Properties；权限/异常/空内容显示 Snackbar
  - 外部分享：`ACTION_PROVIDE_URL` 返回数据后取 URI 与可选 `EXTRA_NAME` 创建 External 配置
  - 创建中显示进度遮罩
- 设备验证：
  - 配置 + → 更多导入方式 → 新建配置页显示“内置方式”卡片（文件 / URL / 二维码）
  - 点击“文件”创建待定配置并进入配置属性页（名称“新配置”、File 类型 URL/自动更新不可编辑）
  - 从 Properties 返回后新建页仍在；返回配置页后 pending 配置已被清理，列表仍为原有 2 个配置
  - 本机没有声明 `ACTION_PROVIDE_URL` 的应用，因此“从其他应用导入”分组未显示；未测试扫码

### 3.8 应用设置页（已提交）

- `AppSettingsActivity` 已改写为 Compose Activity，新增 `ui/appsettings/AppSettingsScreen.kt`。
- 设置页“高级”卡片末尾新增“应用设置”入口（紫色齿轮图标）。
- 页面内容：
  - 行为：自动重启（`RestartReceiver` 组件启用状态）
  - 界面：隐藏应用图标（`UiStore.hideAppIcon` + `MainActivityAlias` 组件状态）、从最近任务隐藏（`UiStore.hideFromRecents` + 应用到当前所有 AppTask）
  - 服务：显示流量（`ServiceStore.dynamicNotification`，Clash 运行中禁用并显示“断开连接后可修改”）
  - 暗黑模式未重复放入本页，统一由设置主页“主题”入口管理
- `ComposeMainActivity.onCreate` 补上启动时按 `hideFromRecents` 设置任务属性（原 `BaseActivity` 的逻辑，Compose 主界面此前缺失）。
- 设备验证：
  - 设置 → 高级 → 应用设置可正常进入
  - 行为/界面/服务三个分组显示正常
  - 自动重启开关可切换并写回组件状态（测试后已恢复关闭）
  - 隐藏应用图标与从最近任务隐藏未实际切换，避免影响用户设备；未在 Clash 运行状态下验证“显示流量”禁用态

### 3.9 异常页（已提交）

- `ApkBrokenActivity` 已改写为 Compose Activity：
  - 提示卡片：“应用缺少必要的运行组件，这通常由于下载不完整的 apk 导致。”
  - “重新安装”分组：Github Releases 链接（`ACTION_VIEW` 打开）
- `AppCrashedActivity` 已改写为 Compose Activity：
  - 后台读取 `SystemLogcat.dumpCrash()` 与版本信息（保留 `Log.i` 输出）
  - 加载中显示进度；日志为空显示“暂无崩溃日志”
  - 崩溃日志卡片：等宽小字，`SelectionContainer` 支持长按选择
- 设备验证：
  - 通过临时导出的调试方式分别启动两个页面
  - 应用损坏页布局、提示文案与链接入口显示正常
  - 应用崩溃页可读取并显示 crash log（本机无崩溃记录，显示为版本信息日志）
  - 临时 `android:exported` 改动已还原为 `false`，最终包已重装

### 3.10 兼容入口收口（已提交）

- 评估结论：
  - `ExternalControlActivity` 本身是无界面跳板（`clash://install-config` 安装配置、启停/切换 Clash、动态快捷方式），无需 Compose 迁移，保留现状。
  - 旧 `MainActivity` 仍被 `Components.MAIN_ACTIVITY`（通知栏点击、VPN 设置）、`QS_TILE_PREFERENCES`、`APPLICATION_PREFERENCES`、拨号暗码等入口使用，此前会打开旧 View UI。
- 改动内容：
  - `MainActivity` 改为 `ComponentActivity` 兼容跳板：`onCreate` / `onNewIntent` 统一跳转到 `ComposeMainActivity` 并结束自身（无窗口动画）。
  - `ComposeMainActivity` 迁入原 `MainActivity` 的动态快捷方式创建（切换/启动/停止 Clash）与 `POST_NOTIFICATIONS` 权限请求。
  - `DialerReceiver` 暗码入口改为直接打开 `ComposeMainActivity`（应用图标隐藏时也可从拨号盘打开 Compose UI）。
- 设备验证：
  - `am start` 旧 `MainActivity` 入口后，前台为 `MainActivityAlias`（Compose 首页），旧 View 首页不再出现
  - 检查动态快捷方式已注册（`toggle_clash` / `start_clash` / `stop_clash`，指向 `ExternalControlActivity`）
  - 拨号暗码广播无法从 adb shell 发送（系统权限限制），逻辑改动简单，未做真机触发验证

### 3.11 分应用代理图标加载优化（已提交）

- 问题：`AccessControlViewModel.loadInstalledApps` 通过 `PackageInfo.toAppInfo` 同步为全部应用加载图标，首次进入需数秒。
- 改动：
  - 列表加载阶段只读取名称/包名/安装时间/更新时间等元数据，不再加载图标
  - `AccessControlScreen.AppRow` 改为 `produceState` + `Dispatchers.IO` 异步加载图标，带 `ConcurrentHashMap` 内存缓存（按包名 + 更新时间）
  - 图标未加载完成时显示浅色占位方块，加载后显示应用图标
- 设备验证：
  - 进入分应用代理后列表快速出现（约 1 秒内可见列表与首屏图标）
  - 首屏图标与滚动后的新行图标均正常加载，无空白残留

### 3.12 弹窗与输入框样式统一（已提交）

- 新增共享组件：
  - `NetClashDialog`：白色卡片、24dp 圆角、无阴影 Elevation、标题 `titleLarge`、正文 `bodyMedium`、主按钮用 `accentText`（危险操作用 `error`）、取消按钮用 `textSecondary`
  - `NetClashTextField`：12dp 圆角、白色底、聚焦主色描边、未聚焦淡灰描边、错误红色、统一光标/标签/占位/辅助文案配色
- 已替换全部 Compose 页面里的 `AlertDialog` / `OutlinedTextField` / `BusyDialog` 样式；`ProfilesScreen.BusyDialog` 也改为白色卡片 + 主色进度圈。
- 设备验证：
  - 配置“编辑”弹窗：白色卡片 + 三个圆角输入框，取消灰、确定蓝，显示正常
  - 设置“主题”弹窗：白色卡片 + 单选列表，显示正常
  - 配置“删除”确认弹窗：白色卡片、危险操作红色“删除”文字，显示正常（已取消，未实际删除）

### 3.13 专项验收记录

- **暗色模式专项检查（已通过）**：
  - 静态扫描：非 theme 目录的硬编码颜色仅用于功能图标、遮罩与白色图标，「`FloatingSurface` / `NetClashDropdownMenu` 已按深浅主题分支」。
  - 设备切到“深色”检查：设置主页、首页（连接状态/流量）、配置页、代理页（模式卡/策略组/节点网格）、配置属性页、属性名称弹窗，文字/卡片/选中态/底部导航/弹窗对比度均正常。
  - 检查后已把主题恢复为“跟随系统”。

### 3.14 旧代码清理（已提交）

- 已删除：
  - 旧 View Activity：`SettingsActivity`、`ProfilesActivity`、`ProxyActivity`、`NetworkSettingsActivity`、`OverrideSettingsActivity`、`MetaFeatureSettingsActivity` 及 AndroidManifest 声明
  - `BaseActivity.kt`、`util/Activity.kt`（`ActivityResultLifecycle`）
  - `design` 模块：全部旧 `*Design.kt`、`adapter/`、`component/`、`dialog/`、`preference/`、`ui/`、`view/` 以及旧 `model/`、`util/` 文件
  - `design` 资源：`layout/`、`menu/`、`anim/` 全部删除；`drawable/` 仅保留旧主题样式仍引用的 `bg_bottom_sheet.xml`
- `design` 模块仅保留 Compose 新版仍依赖的内容：
  - `model/AppInfo.kt`、`AppInfoSort.kt`、`DarkMode.kt`、`File.kt`、`LogFile.kt`
  - `store/UiStore.kt`
  - `util/I18n.kt`（`format`、`toBytesString`）、`util/Interval.kt`（`elapsedIntervalString`）
- 构建配置清理：
  - 移除 `kotlin("kapt")`（`app`、`design`）
  - 移除根 `build.gradle.kts` 的 `dataBinding` 配置（工程内已无任何 XML 布局）
  - 精简 `design`、`app` 模块依赖（移除 appcompat/coordinator/recyclerview/fragment/viewpager/zxing 等）
- 保留项：
  - `ExternalControlActivity`（无 UI 跳板）与旧 `MainActivity`（Compose 兼容跳板）
  - `design` 的 `values*` 字符串/主题资源（App 仍使用其中的快捷方式、外部控制、日志等文案及 `BootstrapTheme` 父主题）
- 验证：
  - `:app:compileAlphaDebugKotlin`、`:app:packageAlphaDebug` 通过
  - ADB 安装成功；应用启动、四个 Tab 与设置页冒烟正常

### 3.15 页标题到卡片间距对齐（已提交）

- TG 实测（联系人页，361×796，约 1.14dp/px）：
  - 标题墨迹底 → 首张卡片顶 ≈ 26dp；胶囊底 → 卡片顶 ≈ 12.5dp；标题中心 → 卡片顶 ≈ 33.6dp
- 调整前 App（1440×3168 @560dpi，3.5px/dp）：标题墨迹底 → 卡片顶 ≈ 43dp（多 17dp）
- Token 调整（`ui/theme/Spacing.kt`）：
  - `topBarActionHeight`：56dp → 52dp
  - `topBarFadeHeight`：16dp → 8dp
  - `pageTop`：8dp → 0dp
- 调整后：标题墨迹底 → 卡片顶 ≈ 26dp，胶囊底 → 卡片顶 ≈ 11dp，与 TG 基本一致；改动全局生效于所有带 `NetClashTopBar` 的页面。
- 已重新打包并安装到设备。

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
- 当前前台页面：NetClash 首页（MainActivityAlias）。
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

- 已完成：旧 View 页面、`BaseActivity`、`design` 旧 UI 代码/布局已删除
- 保留：`ExternalControlActivity`（无 UI 跳板）、旧 `MainActivity`（Compose 兼容跳板）、`design` 的 `values*` 共享字符串与主题资源

### 6.2 现有 Compose 页面待打磨

- 分应用代理的剪贴板导入导出和选择后服务重启逻辑尚未在设备上做实际修改测试。

### 6.3 最终验收与清理

- RTL 专项检查
- 大字体与 TalkBack 专项检查
- Medium / Expanded 宽屏 Rail 专项检查

## 7. 推荐下一步

1. 做 RTL、大字体/TalkBack、宽屏 Rail 专项验收并修复发现的问题。
2. 可选：进一步按引用精简 `design` 的旧多语言字符串资源。

## 8. 协作约定

- 每次只做一个小步骤，完成后停下来给用户验收。
- 视觉判断优先参考 Telegram Android 实测，而不是仅凭猜测。
- 可以用 ADB 打开 Telegram 分身或 NetClash 真实配置验证效果。
- 不读取、不记录用户的配置内容、账号或联系人信息。
- 临时截图和 UI 转储只放在系统临时目录，并在完成后删除。
- 规范细节以 `docs/ui-design-spec.md` 为准。
