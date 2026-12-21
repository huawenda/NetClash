# NetClash UI Design Spec

> 版本：v1.0  
> 日期：2026-12-19  
> 定位：Telegram-inspired 的 NetClash Compose UI 规范，不是 Telegram 的像素级复刻。
>
> 当前实施进度与上下文交接：见 [`ui-migration-progress.md`](./ui-migration-progress.md)。

## 1. 文档目标

本文档用于统一 NetClash 的颜色、字体、间距、形状、组件和页面结构，让现有 Compose 页面逐步接近 Telegram Android 的视觉气质，同时保留 NetClash 自己的产品识别。

目标包括：

- 用大圆角白色卡片承载设置项、代理组和个人信息。
- 用少量高饱和蓝色表达选中、可操作和关键状态。
- 用清晰的字阶、充足留白和稳定的行高减少界面噪音。
- 让首页、代理、配置、设置及其子页面共享同一套组件语言。
- 在手机、平板和宽屏设备上保持一致的层级与可触达性。

不包含：

- 不复制 Telegram 的 Logo、图标资产、插画、专有字体或品牌素材。
- 不要求所有页面与 Telegram 完全同构。
- 不把社区 Figma UI Kit 当作官方规范。
- 不在仓库中提交包含个人账号、联系人或聊天内容的截图。

## 2. 参考依据

本规范结合以下材料整理：

- 用户在 Telegram Android 中提供的界面截图。
- 通过 ADB 在 Telegram Android 上额外采集的设置、通知、数据与存储、聊天设置和联系人页面。
- 设备逻辑参数：`1440 × 3168 px`，`560 dpi`，约 `411 dp` 宽，`1 dp ≈ 3.5 px`。
- Telegram 官方资源：
  - [Telegram Mini Apps Design Guidelines](https://core.telegram.org/bots/webapps#design-guidelines)
  - [Telegram Brand Guidelines](https://telegram.org/brand)
- Telegram 开源客户端作为“活规范”：
  - [Telegram Android](https://github.com/DrKLO/Telegram)
  - [Theme.java](https://github.com/DrKLO/Telegram/blob/master/TMessagesProj/src/main/java/org/telegram/ui/ActionBar/Theme.java)
  - [Telegram iOS](https://github.com/TelegramMessenger/Telegram-iOS)
  - [Telegram Desktop](https://github.com/telegramdesktop/tdesktop)
  - [Telegram Web K](https://github.com/morethanwords/tweb)

本文中的“实测值”来自截图与界面树换算；暗色值和速度值属于 NetClash 的落地建议。

## 3. 设计原则

### 3.1 内容放在卡片里，层级靠留白

页面背景是浅冷灰，主要内容放在纯白大圆角卡片中。优先通过卡片间距和按需使用的组内分隔线区分信息，不使用重阴影、渐变边框或多层描边。

### 3.2 一个页面只突出一种主色

蓝色只用于可点击文字、选中态、开关、滑块、关键数值和主操作。普通文本保持深灰，说明文本保持中灰，避免整页多色竞争。

### 3.3 图标是识别入口，不是装饰

设置中心使用彩色圆角方形图标帮助扫读；详情列表优先使用单色线性图标。只有需要快速跳转或状态识别时才添加图标。

### 3.4 行高服从手指，信息服从扫读

可点击区域不小于 `48 dp`。常用设置行取 `60–64 dp`，紧凑联系人行取 `56 dp`。主标题、说明文字和右侧操作按固定基线排列。

### 3.5 页面结构先于动画

任何动效都不能改变布局或延迟操作反馈。导航选中、开关、滑块和主题切换使用短促、稳定的过渡。

### 3.6 借鉴语言，不复制品牌

保留 NetClash 的名称、图标、业务信息和网络工具属性。Telegram 只作为布局、配色和组件节奏的参考。

## 4. 基础 Token

### 4.1 颜色

#### 浅色主题

| Token | 实测值 | 用途 |
| --- | --- | --- |
| `surfaceCanvas` | `#F1F1F3` | 页面背景 |
| `surfaceCard` | `#FFFFFF` | 内容卡片、分组容器 |
| `surfaceFloating` | `#FCFCFC` | 悬浮底部导航、顶部胶囊 |
| `surfaceSelected` | `#EAF5FC` / `#EBF6FD` | 底部导航选中胶囊 |
| `accent` | `#229AF0` | Switch、滑块、FAB、主操作 |
| `accentText` | `#298ACF` | 卡片内分组标题、蓝色操作文字 |
| `accentStrong` | `#1A91E6` | 导航选中图标与文字 |
| `textPrimary` | `#1A1D21` | 标题、正文、主要图标 |
| `textSecondary` | `#82868A` | 说明、副标题、未选中内容 |
| `divider` | `#EBEBEB` | 行分隔线 |
| `controlOff` | `#A6ADB3` | 关闭状态 Switch |
| `error` | `#E54055` | 错误、危险操作 |

实现时建议将 `#298ACF` 和 `#1A91E6` 都映射到接近的语义角色，不要在页面中散落多个近似蓝色。若需要简化，可以采用：

- `accent = #229AF0`
- `onAccent = #FFFFFF`
- `accentContainer = #EAF5FC`
- 文本型主色通过 `accent` 与 `onAccentContainer` 的语义组合获得。

#### 暗色主题建议

以下不是截图实测值，而是与浅色体系对应的推荐值：

| Token | 建议值 | 用途 |
| --- | --- | --- |
| `surfaceCanvas` | `#0F1012` | 页面背景 |
| `surfaceCard` | `#1B1C1F` | 内容卡片 |
| `surfaceFloating` | `#202124` | 悬浮导航、顶栏胶囊 |
| `surfaceSelected` | `#17364B` | 导航选中胶囊 |
| `accent` | `#4CA8F1` | 主要操作与开启态 |
| `accentText` | `#62B5F3` | 分组标题与操作文字 |
| `accentStrong` | `#72C2FF` | 导航选中内容 |
| `textPrimary` | `#F2F3F5` | 主文本 |
| `textSecondary` | `#92979E` | 辅助文本 |
| `divider` | `#2C2E33` | 分隔线 |
| `controlOff` | `#5D626A` | 关闭状态 Switch |
| `error` | `#FF6B7A` | 错误与危险操作 |

暗色模式仍保持中性灰底，不沿用当前偏蓝的 `#0F131C` 作为最终目标；蓝色只保留给强调信息。

#### 功能图标色

设置中心的功能图标使用低对比度的同色系纵向渐变，不直接使用纯色大圆。

| 语义 | 主色范围 | 建议用途 |
| --- | --- | --- |
| 账号 / 通用连接 | `#1690E4` → `#1BA2EC` | 账号、连接、同步 |
| 代理 / 路由 | `#376AE9` → `#3E72ED` | 代理组、规则、路由 |
| 配置 / 文件 | `#158EE4` → `#1A9EEA` | 订阅、文件、导入 |
| 隐私 / 安全 | `#31B938` → `#4CC643` | 安全、权限、访问控制 |
| 通知 / 警告 | `#E54055` → `#F04D55` | 通知、错误、停止服务 |
| 设备 / 网络 | `#2FBBCD` → `#2DB7CC` | 设备、TUN、网络接口 |
| 功能 / 扩展 | `#ED9B19` → `#EE9C1A` | 内核功能、扩展能力 |
| 能耗 / 性能 | `#EC7D27` → `#EE812A` | 性能、省电、流量 |
| 语言 / 个性化 | `#BD69F0` → `#AD5FE7` | 主题、语言、外观 |

渐变两端色差控制在约 `8%–12%`，避免高饱和霓虹效果。

### 4.2 字阶

建议在 `Type.kt` 中固定以下产品字阶，组件只引用语义样式：

| 样式 | 字号 / 行高 | 字重 | 用途 |
| --- | --- | --- | --- |
| `profileName` | `30 / 36 sp` | Bold | 设置页个人名称 |
| `pageTitle` | `20 / 28 sp` | SemiBold | 顶栏页面标题 |
| `heroValue` | `24 / 30 sp` | SemiBold | 首页流量、状态主数值 |
| `rowTitle` | `16 / 22 sp` | Medium | 列表主标题、设置项 |
| `rowSubtitle` | `14 / 20 sp` | Regular | 列表说明、状态描述 |
| `sectionTitle` | `14 / 20 sp` | SemiBold | 卡片内蓝色分组标题 |
| `rowValue` | `16 / 22 sp` | Regular | 右侧数值、选项、操作文字 |
| `caption` | `13 / 18 sp` | Regular | 辅助说明、空状态提示 |
| `navLabel` | `12 / 16 sp` | Medium | 底部导航标签 |
| `button` | `15 / 20 sp` | SemiBold | 按钮和弹窗主操作 |

实现要求：

- 不使用小于 `12 sp` 的正文或标签。
- 大字体模式下允许设置行自然增高，不使用固定高度裁剪文本。
- 卡片标题与行标题不要同时加粗，保持单一视觉重心。

### 4.3 间距

实测规格：

| Token | 实测值 | 说明 |
| --- | --- | --- |
| `pageHorizontal` | `12 dp` | 卡片到屏幕左右边缘 |
| `cardGap` | `12 dp` | 相邻卡片之间 |
| `cardPadding` | `20 dp` | 卡片内标题与内容左右留白 |
| `rowHorizontal` | `18–20 dp` | 列表行左右留白 |
| `rowIconGap` | `14–18 dp` | 图标与文本列之间 |
| `rowMinHeightCompact` | `56 dp` | 联系人、紧凑列表 |
| `rowMinHeightSingleLine` | `50 dp` | 单行设置、单行 Switch、单行值设置（实测 `176 px`） |
| `rowMinHeightHub` | `60 dp` | 双行功能入口 |
| `rowMinHeightRich` | `64 dp` | 双行设置、双行 Switch、通知开关行（实测 `224 px`） |
| `sectionHeaderHeight` | `40 dp` | 卡片内分组标题区域（实测 `141 px ≈ 40.3 dp`）：上 `12 dp` + 文字行 `20 dp` + 下 `8 dp` |
| `sectionTitleGap` | `8 dp` | 标题文字框底到下方内容区边界的留白（`SectionHeader` 底部） |
| `sectionContentTopGap` | `8 dp` | 标题下首个内容行/容器的顶部留白（`HubRow` / `SettingRow` 等自带）；与 `sectionTitleGap` 合计 **标题→首行内容 `16 dp`**，以设置页为统一基准 |
| `minTouchTarget` | `48 dp` | 所有可点击控件的下限 |

对现有 `NetClashSpacing` 的落地方向：

- `cardMargin` 从 `12 dp` 开始，与现有值一致。
- 页面紧凑模式横向边距由 `16 dp` 调整为 `12 dp`。
- `cardPadding` 与 `rowHorizontal` 最终建议为 `20 dp`。
- 常量命名使用语义，不在页面中直接写 `16.dp`、`20.dp`。

### 4.4 圆角与尺寸

| 元素 | 规格 |
| --- | --- |
| 内容卡片 | `16 dp` 圆角 |
| 对话框 | `20 dp` 圆角（与主卡/底部抽屉一致），中性卡片渐变 + 1dp 高光描边 + 三层 `dropShadow` 柔和投影 |
| 功能图标容器 | `28 × 28 dp`，约 `9 dp` 圆角 |
| 头像 | `44 dp` 圆形 |
| 设置页大头像 | `92 dp` 圆形 |
| FAB | `48 dp` 圆形 |
| 顶栏返回按钮 | `46 dp` 圆形 |
| 顶栏右侧操作胶囊 | 高 `46 dp`，圆角全圆；双按钮约 `84 × 46 dp`（实测 `292 × 162 px`），单按钮 `46 × 46 dp` 正圆 |
| 底部悬浮导航 | 高 `55.5 dp`，圆角全圆（实测 `194 px`） |
| 导航选中胶囊 | 约 `82 × 48 dp`，圆角全圆 |
| Switch | 轨道约 `34 × 20 dp` |
| Slider 拇指 | `12–14 dp` |
| Slider 轨道 | `4–5 dp` |
| 分隔线 | `1 dp` |
| 主题缩略卡 | 约 `80 × 104 dp`，`12 dp` 圆角 |

### 4.5 动效

> 完整的 Token、组件配方、分页面规格、实施阶段与验收方案见 [ui-motion-spec.md](./ui-motion-spec.md)。

延续现有 `NetClashMotion`，并补充交互目标：

| 场景 | 建议 |
| --- | --- |
| 行 / 卡片按压 | 立即反馈，透明度或叠加层变化，不做明显缩放 |
| 导航选中胶囊 | 约 `220–320 ms` 弹簧或缓动 |
| Switch 切换 | 约 `160–200 ms` |
| Slider 拖动 | 跟手，无额外延迟 |
| 主题切换 | 颜色过渡约 `180–240 ms` |
| FAB 按下 | 缩放到 `0.96`，释放回弹 |
| 页面进入 | 轻量淡入或短距离位移，不超过 `250 ms` |
| 列表刷新 | 保持现有内容，禁止整页闪烁 |

当系统开启“减少动画”时，将空间移动替换为短淡入淡出或直接切换。

## 5. 布局与导航

### 5.1 页面框架

- 背景使用 `surfaceCanvas`。
- 内容左右边距 `12 dp`。
- 卡片宽度随可用空间自适应，最大内容宽度建议 `600 dp`。
- 内容卡片默认无可见阴影；悬浮导航和极少数浮层可使用 `1–6 dp` 低阴影。
- 列表滚动时，顶部栏与页面背景同色，不形成独立色带。

### 5.2 顶栏

顶栏遵循以下规则：

- 页面标题居中，`20 sp`，SemiBold，单行省略。
- 返回、搜索、更多等操作使用白色圆形或白色胶囊按钮，不使用裸露的 Material 默认图标按钮。
- 返回按钮直径约 `46 dp`，系统触控安全区内的最小可点击区域仍为 `48 dp`。
- 多个右侧操作放在同一个约 `46 dp` 高的胶囊中；两个操作时胶囊宽约 `84 dp`，单个操作可使用 `46 dp` 圆按钮。
- 胶囊内双操作时每个槽位约 `42 × 46 dp`；只有一个操作时扩为 `46 × 46 dp`，保证外轮廓是正圆而不是椭圆。图标使用 `24 dp` 画布，可见笔画约 `16–18 dp`，启用态颜色为 `textPrimary`。
- 悬浮胶囊和返回圆按钮统一使用 `1 dp` 高光描边与柔和环境阴影；浅色描边为白色，暗色描边为 `12%` 白色。
- 浅色悬浮阴影建议使用 `#1A1D21` 约 `16%` 透明度，阴影扩散约 `8–10 dp`，避免纯黑重阴影。
- 顶栏右侧与左侧按钮都保留至少 `6–8 dp` 的屏幕边距。
- 顶栏背景与页面背景一致，按钮使用 `surfaceFloating` 与轻微阴影区分。
- 可页面滚动的内容可以进入顶栏下方；顶栏主体使用约 `88%–98%` 的页面底色遮罩，底部追加 `16 dp` 从底色到透明的渐隐，形成类似 Telegram 的遮挡/渐影效果。
- 固定内容页如果整体不滚动，可以继续为顶栏预留完整布局空间，不强求穿透。

### 5.3 Compact 底部导航

适用于宽度 `< 600 dp`：

- 使用居中的悬浮胶囊，而不是贴底全宽导航栏。
- 高度 `55.5 dp`，最大宽度约 `329 dp`；两侧各保留约 `40 dp` 时最接近 Telegram 的视觉比例。
- 窄屏可使用 `min(可用宽度 - 24 dp, 330 dp)`，避免固定宽度溢出。
- 底部距离手势导航区域约 `8 dp`。
- 入口宽度按标签自适应：选中背景宽度约等于 `max(标签宽度, 24 dp 图标) + 左右各 23.5 dp`。实测 2 字约 `71 dp`、3 字约 `83 dp`、4 字约 `95 dp`。
- 选中背景高度固定 `48 dp`，宽度跟随当前入口；标签较短时，剩余空间平均分配为入口间距，不强行拉宽选中胶囊。
- 图标 `24 dp`，标签 `12 sp`；图标和标签同时着色，不能只依靠文字颜色表示选中。
- 背景使用 `surfaceFloating`，圆角全圆，不使用模糊背景。
- 悬浮导航后方增加约 `24 dp` 的底部渐隐：从透明过渡到 `surfaceCanvas`，让滚动到导航后方的页面内容自然淡出。

悬浮材质：

- 与顶栏共用 `FloatingSurface`：`1 dp` 高光描边 + 约 `10 dp` 中性柔和阴影。
- 选中胶囊与选中图标、文字同时使用 `surfaceSelected` 与 `accentStrong`；未选中内容使用 `textPrimary`。
- 页面底部为悬浮导航预留 `floatingNavHeight + 16 dp` 的额外滚动空间。

### 5.4 Medium / Expanded 导航

适用于宽度 `≥ 600 dp`：

- 保持现有 `WideNavigationRail`。
- `600–839 dp` 使用收起态，`≥ 840 dp` 使用展开态。
- Rail 背景使用 `surfaceContainerLow`，分隔线与 `divider` 一致。
- 宽屏内容最大宽度 `600 dp`，超出部分居中；数据密集页面可采用两栏，但每栏保持同一卡片语言。

### 5.5 FAB

- 仅在列表页或明确需要“新建 / 添加”时显示。
- 直径 `48 dp`，`accent` 背景，白色 `24 dp` 图标。
- 位于右下角，距离页面边缘 `16–20 dp`，并避开底部悬浮导航。
- 同一页面最多一个主 FAB。

## 6. 组件规范

### 6.1 GroupedCard

用途：设置分组、功能列表、联系人分组、代理组容器。

结构：

```text
GroupedCard
├─ optional CardSectionHeader
└─ rows (0..n)
```

规格：

- 背景 `surfaceCard`，圆角 `16 dp`。
- 卡片间距 `12 dp`。
- 可选分组标题放在卡片内部顶部，高 `40–44 dp`，左内边距 `20 dp`。
- 分组标题使用 `sectionTitle` 和 `accentText`。
- 分隔线不是每张卡片的必选项，按下方“分隔线使用标准”启用。
- 需要分隔线时，使用 `divider`，厚 `1 dp`；有图标或头像的列表从文本列开始，无图标列表从 `rowHorizontal` 开始；右端贴到卡片边缘。

#### 分隔线使用标准

分隔线默认关闭。卡片优先通过留白、对齐、图标和行高形成分组；只有行内容较密集时才使用分隔线。

| 场景 | 是否使用 | 说明 |
| --- | --- | --- |
| `HubRow` 设置中心：彩色图标 + 标题 + 描述 | 不用 | 28dp 图标和稳定留白已经形成清晰扫描节奏 |
| `CompactListRow`：联系人、头像、代理节点 | 不用 | 头像或前置图标是天然的行视觉锚点 |
| 信息摘要行：图标 + 标题 + 数值 | 不用 | 通常仅 2–3 行，行距已经足够清楚 |
| 只有一行的卡片 | 不用 | 没有相邻行需要区分 |
| 详情设置表单：2 行及以上，带副标题、Switch、选择器或同类控件 | 使用 | 行高较大、控件密集，需要水平分隔线辅助扫读 |
| 高密度文字设置卡：5 行及以上且没有副图标 | 可使用 | 通过细线减少长列表串行 |
| 卡片内分组标题与第一行之间 | 不用 | 标题区域已经建立分组边界 |
| 最后一行之后 | 不用 | 卡片底边就是视觉边界 |
| 跨卡片或不同逻辑分组之间 | 不用 | 使用 `12 dp` 卡片间距，不用分隔线代替拆卡 |
| 整行带选中背景或独立色块的列表 | 不用 | 由色块定义边界，避免分隔线与高亮叠加 |

执行规则：

- 同一张卡片内保持一致：要么所有相邻同类行使用分隔线，要么全部省略，不能间隔出现。
- 一张卡片只承载一个逻辑分组；如果一组行不需要分隔线、另一组需要，直接拆成两张卡片。
- 使用分隔线时，从文本列开始而不是从卡片圆角边缘开始；右侧延伸到卡片边缘。
- 不使用透明度叠加强化或弱化分隔线，颜色统一为 `divider`。

对现有代码：

- 当前 `SettingsSection` 将标题放在卡片外。新页面应增加“卡片内标题”变体，或在迁移时把 `SectionHeader` 移入卡片顶部。
- 不要复用 `Card` 默认阴影和默认色，显式指定 `surfaceCard` 与 `elevation = 0.dp`。

### 6.2 HubRow

用途：设置中心、功能入口、需要彩色图标识别的双行入口。

布局：

```text
[28dp icon]  14dp  [Title
                    Subtitle]   optional trailing
```

规格：

- 最小高度 `60 dp`，整行可点击。
- 左侧内边距 `18 dp`，彩色图标容器 `28 dp`。
- 文本列从卡片左边缘约 `64 dp` 开始。
- 标题 `rowTitle`，副标题 `rowSubtitle`，默认最多两行。
- 右侧可显示简短值、徽标或状态；默认不显示 Chevron，整行点击语义由交互反馈表达。
- 图标容器使用功能色渐变和白色图形；未选中状态下不使用蓝色描边。

### 6.3 DetailRow / ValueRow

用途：通知、数据存储、网络、覆写设置等详情页。

规格：

- 单行文本最小高度 `50 dp`；包含说明的双行行高 `64 dp`。
- 无图标时，标题从 `rowHorizontal` 开始。
- 有单色图标时，图标槽位建议 `32 dp`，文本列从约 `64 dp` 开始。
- 标题 `rowTitle`，说明 `rowSubtitle`，右侧值 `rowValue`。
- 可操作的值或操作文字使用 `accentText`，普通信息值使用 `textSecondary`。
- 整行作为点击区域，点击后可进入下一级或弹出选择器。

### 6.4 SwitchRow

用途：通知开关、功能开关、自动更新等。

规格：

- 整行执行 `toggleable`，不是只让 Switch 可点。
- 单行文字最小高度 `50 dp`；带副标题时使用 `64 dp`。
- 右侧 Switch 约 `34 × 20 dp`；开启 `accent`，关闭 `controlOff`。
- 文字区与 Switch 的间距至少 `16 dp`。
- Switch 右侧内边距 `20 dp`。
- 分隔线绘制在行高内部，不额外增加整行高度。
- 状态必须同时通过开关位置和颜色表达。
- 设置行整体禁用时，文字和控件统一降低透明度，但不能变成不可辨识的浅灰。

### 6.5 CompactListRow

用途：联系人、节点、订阅项等高频列表。

规格：

- 最小高度 `56 dp`。
- 头像或前置图标 `44 dp`，左边距 `14 dp`。
- 文本与前置视觉间距 `14 dp`。
- 标题 `16 sp`，副标题 `14 sp`。
- 在线、可用、当前选中状态使用 `accent`；离线或未选中使用 `textSecondary`。
- 行尾部可放置延迟值、开关、更多按钮或选中标记。
- 分隔线从文本列开始。

### 6.6 数据摘要行

用于“存储使用情况 22.7 MB”“流量使用情况 10.4 MB”等场景：

- 行高 `50–56 dp`。
- 左侧 `28 dp` 彩色图标，中间标题，右侧蓝色数值。
- 数值右对齐并保持单行；单位与数字使用同一文本样式。
- 可作为 GroupedCard 的第一组内容。

### 6.7 主题缩略卡

用于主题颜色或外观选择：

- 单卡约 `80 × 104 dp`，圆角 `12 dp`。
- 卡片内展示两个简化气泡预览，不显示真实消息。
- 选中卡片增加约 `2 dp` 蓝色外描边和轻微外扩，避免只靠小圆点标记。
- 横向排列，间距 `8–12 dp`；可横向滚动。
- 缩略图必须反映真实背景色、气泡色和文字对比度。

### 6.8 Slider

用于字号、圆角、透明度等连续值：

- 轨道高 `4–5 dp`，未激活部分使用 `divider` 附近的浅灰。
- 已激活部分和拇指使用 `accent`。
- 拇指直径 `12–14 dp`。
- 当前数值以 `accentText` 显示在右侧，不悬浮遮挡轨道。
- 整块卡片顶部保留蓝色参数标题。

### 6.9 按钮与轻操作

- 主按钮：`accent` 背景、白色文字、全圆或 `16 dp` 圆角、高 `48–52 dp`。
- 次按钮：`surfaceSelected` 背景、`accentText` 文字。
- 文本操作：仅使用蓝色文字，不额外加边框。
- 危险操作：使用 `error`，不要与普通关闭或断开操作共用红色。

### 6.10 对话框

NetClash 弹窗自绘，统一采用卡片材质（`surfaceCard` 底 + 大圆角 + 浮层描边与柔和阴影），分为 3 种类型，另有操作列表、忙碌两种辅助形态。

**通用**

- 容器：`NetClashShapeTokens.dialog`（`20 dp` 圆角，与 `hero` 主卡/底部抽屉一致）的 `NetClashDialogSurface`：中性卡片渐变（浅色纯白 → `surfaceCanvas`；暗色 `surfaceCard` + `7%` 白 → `surfaceCard` 混 `65%` `surfaceCanvas`，不加彩色染色）+ `1 dp` 顶部高光渐变描边（浅：白 → `divider` `90%`；暗：白 `18%` → `6%`）+ **三层 `Modifier.dropShadow` 真实阴影**（Compose 1.9 原生）：扩散影 radius `40 dp` / 下移 `18 dp`（浅 `#5C0E1A2B`，暗黑 `67%`）、环境影 radius `16 dp` / 下移 `6 dp`（浅 `#1F0E1A2B` / 暗 `30%`）、贴边接触影 radius `6 dp` / 下移 `2 dp`（浅 `#330E1A2B` / 暗 `50%`）；宽度上限 `340 dp`，屏幕左右留白 `28 dp`。
- 遮罩：深蓝黑而非纯黑（浅 `#0B1524` `38%`、暗 `#04080E` `62%`）；**必须关闭平台 Dialog 窗口默认 dim**：在 `app/src/main/res/values/themes.xml` 覆盖 Compose 的 `FloatingDialogWindowTheme`（`android:backgroundDimEnabled=false` + `windowClipToOutline=false`）；不要在代码里沿 `LocalView` 找 `DialogWindowProvider` 清 dim——Compose 1.9 的 Dialog 内容继承的是宿主 Activity 的 `LocalView`，沿父链找不到 Dialog 窗口，会导致平台 dim 与自绘遮罩叠加双重压暗、阴影完全不可见。遮罩淡入 `160 ms`、淡出 `140 ms`；点击遮罩或返回关闭。
- 标题与关闭：标题居中 `18 sp` Bold（行高 `24 sp`），顶部留白 `24 dp`，左右各 `52 dp` 避让关闭按钮；右上角固定关闭按钮：`44 dp` 触控热区，内嵌 `28 dp` `surfaceCanvas` 圆底 + `15 dp` `ic_close` 次要色（`contentDescription = "关闭"`），点击走弹窗退场动效。
- 内容超过可用高度时内部垂直滚动；键盘弹出时卡片上移避让。
- 胶囊按钮：整宽、最小高度 `52 dp`、全圆角、文案 `16 sp` SemiBold 居中，保留 ripple。
  - 主按钮：accent 渐变（提亮 `16%` → 压暗 `18%`）+ `1 dp` 白色高光描边（白 `28%`，禁用白 `10%`）+ 白色文字 + **与中性按钮同款贴边投影**（`dropShadow` radius `8 dp` / 下移 `3 dp`，浅 `#3D0E1A2B` / 暗黑 `50%`，让主按钮与取消按钮同样浮起）+ 一层很淡的 accent 光晕（radius `16 dp` / 下移 `8 dp`，浅 `22%` / 暗 `32%`）保留强调感；禁用为 `accent` `35%` 纯色、无投影。与中性/破坏性按钮统一带 `1 dp` 描边，按钮组视觉一致。
  - 中性按钮：**必须与弹窗底色可分辨**——弹窗底部渐变为 `surfaceCanvas`，按钮改用更亮一档的底：浅色 `surfaceCard`（白）、暗色 `surfaceCard` 提亮 `10%`；配 `1 dp` 可见描边（浅：`divider` 混 `45%` `controlOff`；暗：白 `16%`）+ 细微贴边阴影（radius `4 dp` / 下移 `2 dp`，浅 `#240E1A2B` / 暗黑 `40%`）+ 主色文字；禁用整体 `38%`。
  - 破坏性按钮：与主按钮对称的实心危险色——`error` 渐变（提亮 `16%` → 压暗 `18%`）+ `1 dp` 白色高光描边（白 `28%`，禁用白 `10%`）+ 白色文字 + 同款贴边投影（radius `8 dp` / 下移 `3 dp`，浅 `#3D0E1A2B` / 暗黑 `50%`）+ 淡 `error` 光晕（radius `16 dp` / 下移 `8 dp`，浅 `22%` / 暗 `32%`）；禁用为 `error` `35%` 纯色、无投影。
  - 强调中性按钮：`surfaceSelected` 底 + `accentStrong` 文字 + accent 细描边（浅 `16%` / 暗 `28%`）。
- 列表项（选项/操作共用）：**内凹控件槽行**——列表左右留白 `12 dp`，每行 `14 dp` 圆角、最小高度 `52 dp`、左右内边距 `14 dp`、行间距 `8 dp`，不再使用整宽分隔线。未选中行 `surfaceCanvas` 底 + `1 dp` 细描边（浅：`divider` 混 `22%` `controlOff`；暗：白 `8%`）+ 主色文案；选中行 `surfaceSelected` 底 + `accent` 描边（浅 `30%` / 暗 `45%`）+ `accentStrong` 文案（底色/描边/文案 `120 ms` 过渡）；禁用整体 `38%`。与表单输入槽、胶囊按钮共用「`surfaceCanvas` 槽 + `1 dp` 描边」的控件语言，避免选项行直接贴在卡片上显得发虚。
- 动效：遮罩淡入 `160 ms`；卡片入场 `200 ms` `fade + scale 0.94→1 + 上移约 6 dp`（EmphasizedDecelerate）；退场 `140 ms` 反向至 `scale 0.97` + 淡出；减少动效时均降级为 `80 ms` 淡入淡出。

**类型 1：单选列表弹窗（`NetClashOptionDialog`）**

- 标题下留白 `16 dp` 起为选项列表（行式列表规格见上）。
- 左侧选项文案 `titleMedium`（`16 sp` Medium），右侧 `22 dp` 单选圈（选中 `accent` `1.8 dp` 外环 + 中心 `52%` 实心圆；未选 `controlOff` 描边圆，颜色 `120 ms` 过渡）。
- 末项下方留白 `12 dp`；无底部操作按钮；强制弹窗靠选择某一项完成交互。

**类型 2：表单输入弹窗（`NetClashFormDialog`）**

- 标题下留白 `18 dp` 为内容区（左右 `20 dp`）。
- 输入框为**填充式内凹输入槽**：`14 dp` 圆角、`surfaceCanvas` 填充底 + `1 dp` 描边（浅：`divider` 混 `22%` `controlOff`；暗：白 `8%`）；聚焦切 `accent` 描边（`1.5 dp`）且标签变 `accent`，错误态切 `error` 描边与文案；可选标签内嵌在输入槽顶部 `12 sp`（次要色，行高 `14 sp`），与输入文字间 `2 dp`；输入文字 `16 sp` / 行高 `22 sp`；无标签时上下内边距 `12 dp`、有标签时 `9 dp`（单行槽高约 `56 dp`）；错误说明在输入槽下方 `6 dp`、`13 sp`、`error`（非错误时次要色）；支持多行，高度随内容自然增高。
- 内容与按钮间留白 `24 dp`；主色渐变胶囊确认按钮在上，中性胶囊取消按钮在下，间隔 `12 dp`，底部留白 `20 dp`。

**类型 3：二次确认弹窗（`NetClashConfirmDialog`）**

- 标题下留白 `8 dp` 为居中说明 `bodyMedium`（`14 sp` / `20 sp`），`textPrimary` `82%`，左右 `20 dp`。
- 说明下留白 `22 dp` 为胶囊按钮组：确认按钮在上（普通操作为强调中性按钮，破坏性操作为实心 `error` 渐变危险按钮），中性取消按钮在下，间隔 `12 dp`，底部留白 `20 dp`。

**辅助形态**

- 操作列表弹窗（`NetClashActionDialog`，如“添加配置”）：标题下留白 `14 dp`；行式列表同选项弹窗（行尾 `18 dp` `chevron_right` 次要色），末项下方留白 `12 dp`；无底部取消按钮，点击外部或返回关闭。
- 忙碌弹窗（`NetClashBusyDialog`）：同一 `NetClashDialogSurface` 材质与遮罩，宽 `220–280 dp`，内边距 `24 / 26 dp`，居中 `30 dp` 进度圈（`accent`，`2.5 dp` 线宽）+ 文案（切换 `Crossfade 120 ms`），无按钮，禁止返回与点击外部关闭；入场 `scale 0.94→1` + 淡入。
- 底部弹层（如未来使用）需要系统导航栏 inset；破坏性操作使用 `error` 语义。

### 6.11 下拉菜单

- 使用共享浮层样式：`surfaceCard` 背景、`16 dp` 圆角、`1 dp` 高光描边、约 `10 dp` 柔和阴影。
- 菜单宽度 `220–300 dp`，最大高度 `360 dp`；内容区四边有效内边距统一 `8 dp`（Material3 菜单自带上下 `8 dp`，自定义层只补左右 `8 dp`）、项间距 `2 dp`，超出内部滚动。
- 菜单项最小高度 `48 dp`、左右内边距 `10 dp`、`10 dp` 圆角，文字 `16 sp` Medium；选中项为 `surfaceSelected` 浅蓝底 + `accentStrong` SemiBold 文字，不再只是白底勾选。
- 有前导图标时默认 `24 dp` 槽位、与文字间距 `8 dp`；策略组列表与卡片行保持一致：`28 dp` 槽位、`12 dp` 间距、emoji/兜底图标水平左对齐，菜单项文字与卡片标题同左缘。
- 选中项仅用浅蓝底色 + `accentStrong` SemiBold 表达，不叠加勾选图标，避免语义重复；未选中项不保留前导空槽位。
- 禁用项使用 `38%` 透明度；危险操作沿用 `error` 语义。
- 菜单应贴近触发控件弹出，不使用全屏直角白底列表，也不应无高度上限铺满全屏。
- 策略组弹层横向偏移 `-NetClashDropdownContentInset`（`-18 dp`，即菜单左右内边距 `8` + 菜单项内边距 `10`），使菜单项文字/图标与卡片行内容左缘对齐。

### 6.12 提示条（Snackbar / Toast）

- 全应用统一使用 `NetClashSnackbarHost`，不复用 Material3 默认深色直角 Snackbar。
- 容器复用 `FloatingSurface`：`surfaceFloating` 底、`16 dp` 圆角、`1 dp` 高光描边、`10 dp` 柔和阴影，最大宽度 `340 dp`。
- 文案居中、`bodyMedium`、`textPrimary`；内边距左右 `18 dp`、上下 `12 dp`；位置沿用各页面底部内容留白，浮于悬浮导航之上。
- 短提示为紧凑胶囊卡片，长提示在最大宽度内换行，最多两行由 `SnackbarHostState` 时长控制。

## 7. 页面原型

### 7.1 Hub 页：设置首页

结构：

```text
浮动顶栏操作（左上入口 / 右上搜索与更多）
个人头像 + 名称 + 账号说明
第一张 GroupedCard：高频设置入口
第二张 GroupedCard：扩展入口 / 高级功能
底部导航
```

要点：

- 头像区居中，头像约 `92 dp`，名称 `30 sp`。
- 编辑头像等轻操作使用右下角 `26 dp` 蓝色圆形徽标。
- 设置入口每行包含彩色图标、主标题和一句短说明。
- 第一张卡片约放 8–10 个入口；更多入口拆到下一张卡片，避免单卡过长。

NetClash 对应页面：

- `SettingsScreen` 主设置页。
- 首页的“更多功能”入口区，可复用 HubRow，但不要照搬个人资料头部。

### 7.2 详情设置页

结构：

```text
圆形返回按钮 + 居中标题 + 可选右侧更多按钮
GroupedCard(可选蓝色内嵌标题 + 若干行)
GroupedCard(...)
说明文本（位于卡片外）
```

要点：

- 卡片内标题用于组织同类设置，如“聊天通知”“自动下载媒体文件”。
- 卡片外的说明文字使用 `caption` 和 `textSecondary`，左对齐到卡片内容列。
- 功能多时不要用一条长分隔线切出多个视觉区块，拆卡片更好。

NetClash 对应页面：

- 网络设置、覆写设置、内核功能设置。
- 后续迁移的访问控制、文件、日志设置。

### 7.3 实时预览设置页

用途：需要一边调整一边预览结果的设置，例如主题、字号、节点卡片密度。

结构：

- 顶部参数卡片内直接放置实时预览。
- 预览下方接“改变外观”“改变颜色”等可点击行。
- 再下方是横向主题缩略卡、开关和滑块卡片。
- 预览只展示与参数有关的抽象内容，不放入真实敏感数据。

NetClash 对应场景：

- 主题与深色模式。
- 代理节点卡片显示密度。
- 首页流量卡片样式。

### 7.4 列表与 FAB 页

结构：

```text
居中标题 + 搜索/排序圆形按钮
操作入口卡片
分组列表卡片
右下角 FAB
底部悬浮导航
```

要点：

- 操作入口与真实数据分成两张卡。
- 数据卡片可以带卡片内蓝色分组标题，如“按延迟排序”。
- FAB 和底部导航同时存在时，FAB 应位于导航上方且不与其重叠。

NetClash 对应页面：

- 配置列表页。
- 代理策略组与节点列表页。
- 后续如果恢复联系人式分组，可复用此结构。

## 8. NetClash 页面落地建议

### 8.1 首页

**连接主控卡（Hero Card）**

- 容器：`hero` 圆角 `20 dp`，无阴影；使用整卡渐变底色，与白色内容卡片形成明显区分。
  - 已连接：浅色对角渐变 `#43B0F9 → #1D8BEE → #0C60C4`；暗色 `#2C82D8 → #1A5CA9 → #0F3D77`；卡内文字统一白色。
  - 未连接：浅色 `#FAFCFF → #E7F1FD` 冷蓝渐变；暗色 `#213149 → #172131` 深蓝灰渐变；文字使用主/次文本色。
- 背景装饰（`drawBehind`，随卡片圆角裁切）：
  - 柔光：已连接左上角白色径向高光（`16%`）；未连接右上角主色径向柔光（浅色 `12%` / 暗色 `16%`）。
  - 右上角两圈半透明同心弧线（`1.2 dp` 描边，主色/白色，透明度 `10%–16%` 与一半），越出卡片边缘。
- 顶部状态胶囊：`8 dp` 圆点 + 状态文案（`labelMedium`），`1 dp` 描边。
  - 已连接：白色 `18%` 半透明底 + 白色 `20%` 描边，圆点使用亮薄荷绿 `#86F6B6`，文字白色。
  - 未连接：浅色白色 `85%` 底 + `divider` 描边，暗色白色 `10%` 底 + 白色 `12%` 描边，圆点 `controlOff`，文字次要色。
- 网络类型胶囊：紧邻状态胶囊右侧，间距 `8 dp`，与状态胶囊同款底色/描边/文字色，`10 / 6 dp` 内边距；`14 dp` 图标（Wi-Fi 用 `ic_wifi`，移动网络用 `ic_signal_cellular_alt`，与文字间距 `5 dp`）+ 文案 `Wi-Fi` / `移动网络`（`labelMedium`）。由 `HomeViewModel` 通过 `ConnectivityManager` 默认网络回调 + 每秒轮询维护 `HomeUiState.networkTransport`（`WIFI` / `MOBILE`，VPN 网络的 `NetworkCapabilities` 继承底层传输类型）；无默认网络或非 Wi-Fi/蜂窝（如以太网）时隐藏该胶囊。
- 中部状态行：
  - 左侧 `84 dp` 光环容器，绘制两圈 `1.25 dp` 细环（外环半径 `41 dp`、内环约 `33 dp`），外环上带一个 `2.6 dp` 轨道圆点（基准位置约 `-52°`）；已连接使用白色（外 `40%` / 内 `22%` / 点 `95%`），未连接使用次要色（`28%` / `14%` / 点 `45%`）。
  - 已连接时轨道圆点以外环为轨道匀速顺时针公转（`360° / 5 s`，线性缓动，循环）；公转时圆点带轻微光晕（`8 dp` 径向淡出，约 `34%` 透明度）与 6 个沿轨道后方递减的拖尾圆点（起始 `30%` 透明度 / `2.3 dp`，尾端约 `3%` / `1.1 dp`）；未连接或系统关闭动画（`animator_duration_scale = 0`）时保持静止且不绘制拖尾/光晕。
  - 光环中心 `58 dp` 圆形状态徽章：已连接为纯白圆底 + 深蓝 `#1275D6` 电源图标（`30 dp`）；未连接为白色 `92%`（暗色白色 `12%`）圆底 + `1 dp` 描边 + 次要色图标。
  - 右侧两行直接显示内容（不加标题文案）：首行当前节点名 `26 sp` Bold / 行高 `32 sp`，去除开头的旗帜/emoji（`splitLeadingEmoji`），与次行左对齐（未连接时显示“未连接”，获取中回退“—”）；次行出口 IPv4 `titleSmall`（已连接白色 `84%`；查询中显示“获取中…”，失败显示“—”）；**未连接时隐藏次行，不显示占位符**。节点每 `3 s` 与代理页当前策略组同步，节点变化或连接启动时重新查询出口 IP（IPv4 专用端点 `ipv4.icanhazip.com` → `v4.ident.me` 兜底，`6 s` 超时并校验 IPv4 格式）。
- 当前配置与流量信息条：圆角 `14 dp`、`1 dp` 描边、最小高度 `52 dp`，左右两栏并排：
  - 左栏：`30 dp` 图标块 + “当前配置”`labelSmall` + 配置名 `titleSmall`，占 `weight(1f)` 超长省略。
  - 右栏（右对齐，与左栏间距 `md 12 dp`）：“已转发流量”`labelSmall` + 流量数值 `titleSmall`（与配置名同字阶 15 sp / 20 sp Medium；`trafficTotal()` 每秒刷新，不做动画）；数值颜色随状态切换（已连接白色、未连接主色）。
  - 已连接：白色 `15%` 半透明玻璃底 + 白色 `20%` 描边；图标块白色 `22%` 底 + 白色文件图标；小标签白色 `76%`。
  - 未连接：白色 `80%`（暗色 `8%`）底 + 分隔线描边；图标块 `surfaceSelected` + `accentText` 图标；配置名主色（空值次要色）。
- 原独立“流量”卡片已删除，流量元素全部并入连接主卡信息条。
- 主操作按钮：整宽胶囊、最小高度 `52 dp`，居中 `18 dp` 电源图标 + `16 sp` SemiBold 文案。
  - 已连接：纯白底 + `#1275D6` 文字/图标（反色次要操作，不使用 `error`）。
  - 未连接：`accent` 高对比渐变底（提亮 16% → 压暗 20%）+ 白色内容（主操作）。
  - 忙碌：图标替换为 `18 dp` 进度圈，按钮禁用但保持文案与尺寸。
- 状态变化只切换颜色与图标语义，不新增入场动画（动效见 `ui-motion-spec.md` 阶段 3）。

- 公网出口信息不再单独占卡片：改为底部抽屉，触发方式为点击连接主卡右侧的**节点名或出口 IP 区域**。抽屉复用弹窗体系遮罩（浅色 `42%` / 暗色 `56%`）与 `NetClashBottomSheet`：从底部滑入（`220 ms`），顶部 `20 dp` 圆角、`surfaceCard` 底，无阴影；顶部居中 `36 × 4 dp` 拖动条，标题“公网出口”`18 sp` Bold 左对齐 `cardPadding 20 dp`。内容为 5 行只读信息（复用 `SettingRow`，关闭其内置分隔线），顺序 IPv4、IPv6、ISP、ASN、位置（`country · region · city` 去重后用 ` · ` 连接）；行间分隔线使用 `1 dp` `divider`，**左右各内缩 `rowHorizontal 20 dp` 等距**（不沿用设置页单侧缩进样式）。**仅在已连接时获取数据；未连接时清空并全部显示短线 `-` 占位，不展示当前网络的直连出口信息**；已连接但某项失败同样显示 `-`。数据仅参考 NetScope 的功能实现：IPv4（`ipv4.icanhazip.com` → `v4.ident.me`）、IPv6（`ipv6.icanhazip.com` → `v6.ident.me`）、归属（`ipwho.is`：`connection.isp/org`、`connection.asn` → `ASxxxx`、`country/region/city`），`6 s` 超时；**所有查询必须经本机 Clash 本地 HTTP 代理发出**（`TunModule.listenHttp()` 地址写入 `ServiceStore.httpProxyHost/httpProxyPort`，应用侧用 `Proxy.Type.HTTP` 直连该回环端口），否则自身流量绕过 VPN 会拿到直连出口 IP；启动时等待代理端口就绪（最多 `5 s`），断开/节点变化时取消并重新请求，断开清空数据。IPv4 同时用于连接主卡第二行。

- 连接主卡下方新增「延迟检测」卡片：直接复用设置一级页样式 `SettingsSection(dividers = false)` + `HubRow`（带彩色渐变图标块）：标题行 `SectionHeader` 不带右侧按钮；页面顶部支持下拉刷新（`Modifier.pullToRefresh`），指示器使用 NetClash 材质：`surfaceFloating` 圆形底 + `accentStrong` 进度色，停在顶栏下方居中；下拉松手后刷新状态、公网出口（已连接时）与全部延迟检测，完成后收起。4 行固定顺序：百度（真实品牌图标 `ic_brand_baidu` 白标 + 品牌蓝 `#2932E1`，副标题 `www.baidu.com`）、腾讯（`ic_brand_qq` + `#12B7F5`，`www.qq.com`）、GitHub（`ic_brand_github` + `#24292F`，`github.com`）、Google（`ic_brand_google` + `#4285F4`，`www.google.com`）；行尾值 `titleSmall` 右对齐。延迟分档沿用全局 `latencyFastColor/NormalColor/SlowColor` 与阈值：≤100 ms 绿、≤300 ms 黄、>300 ms 或失败红；失败显示“超时”/“不可达”/“检测失败”，检测中显示“…”；未测显示 `-`。实现仅参考 NetScope：4 个 HTTPS 目标并行请求，只等响应头不读响应体，含 DNS/TLS；`4 s` 超时；**不依赖连接状态**：已连接时经本机 Clash HTTP 代理测试，未连接时直连测试，页面进入/刷新、连接启停、节点变化时自动测试，也可通过首页下拉刷新重新检测。

- 连接主卡下方新增「网络连接」入口卡片：`SettingsSection(title = "网络连接", dividers = false)` + 单行 `HubRow`（图标 `ic_route_filled` 主色渐变图标块），标题“实时连接”`titleMedium`、副标题“查看本机所有网络连接状态”`bodyMedium`，行尾 `20 dp` `ic_chevron_right` 次要色；点击从右侧滑入全屏「实时连接」页（见 §8.5），首页外壳保留在底层不销毁。

### 8.2 代理

- 模式切换、策略组选择和节点列表拆成清晰卡片。
- 各卡片标题到首内容统一遵循设置页基准：`SectionHeader` 底部 `8 dp` + 首内容顶部 `8 dp` = `16 dp`（模式分段条、策略组选择行、节点网格/列表容器顶部均补 `sm` 顶部留白）。
- 模式分段控件：整宽 `48 dp` 高、`surfaceCanvas` 胶囊轨道；三段等宽，每段整高 `48 dp` 可点；选中段为纯白 `surfaceCard` 胶囊（`40 dp` 高、四周及项间 `4 dp` 内缩，与轨道形成干净对比，不使用浅蓝底叠灰底）+ `accentStrong` SemiBold 文字，未选中 `textSecondary` Medium；卡片底部留白 `md`（`12 dp`）。
- 策略组选择行：去掉灰色胶囊，改为标准行 `heightIn(min = 48 dp)`（双行内容实际 `60 dp`）、左右 `cardPadding`（`20 dp`）、上下 `sm`（`8 dp`）；左侧 `28 dp` 图标槽：拆分策略组名开头的 emoji 作为独立图标（水平左对齐、相对右侧两行文本垂直居中），无 emoji 时回退为 `surfaceCanvas` 圆角小图标 `ic_route_outlined`；中间与图标间距 `md`（`12 dp`），两行文本共用同一左缘：组名 `titleMedium` `accentStrong`（空值 `textSecondary`）+ 副标题“点击切换策略组”`bodyMedium` `textSecondary`（与设置页 `HubRow` 副标题同字阶，底边视觉留白一致）；右侧 `30 dp` `surfaceSelected` 圆形 + `18 dp` `expand_more` `accentStrong`；整行点击打开原有下拉菜单。
- 节点行沿用 `CompactListRow`：名称、类型、延迟、选中状态。
- 延迟值继续使用现有延迟色，但降低底色饱和度；颜色之外同时显示文本或数值。
- 延迟测试按钮只做一个主操作，其余整理到更多菜单。
- 节点卡片内部滚动，因此卡片底边必须停在悬浮底部导航上方，保留一致的卡片间距和完整圆角，避免底栏看起来像嵌在卡片里。
- 卡片内列表在下方仍有内容时显示底部渐隐提示；顶部不覆盖首行，避免首项发灰。
- 节点列表提供标准单列与紧凑网格两种视图：手机默认双列，宽屏按 `150 dp` 最小列宽自适应多列。
- 紧凑网格使用浅灰圆角节点块、紧凑延迟徽标和蓝色选中标记；视图切换偏好需要持久化。
- 节点视图切换位于「节点」标题行右侧：`36 dp` 触控区 + `30 dp` 浅蓝圆形底（`surfaceSelected`）+ `16 dp` 蓝图标（`accentStrong`，列表/网格随当前视图切换），不显示文字；不改变标题行 `40 dp` 高度与卡片左右布局。
- 紧凑节点块不设固定最小高度，按内容自然收口；上下内边距各为 `8 dp`，网格横向和纵向间距统一为 `6 dp`。
- 紧凑节点标题约 `14 sp`，类型约 `12 sp`；延迟徽标约 `11 sp`，不再强制沿用通用字阶。
- 紧凑网格中延迟徽标固定在首行右上角，与节点名称水平居中；选中勾选位于名称与延迟之间。
- 没有有效延迟数据时直接省略延迟徽标，不显示“—”、空胶囊或其他占位。

### 8.3 配置

**当前配置主卡（ActiveProfileCard）**

- 当前生效的配置独立置顶为蓝色渐变主卡（`hero` 圆角 `20 dp`，渐变与首页已连接主卡一致：浅色 `#43B0F9 → #1D8BEE → #0C60C4`，暗色 `#2C82D8 → #1A5CA9 → #0F3D77`），左上白色高光、右上白色装饰弧线，文字与图标统一白色。
- 顶部说明行：`18 dp` 白色圆形对勾 + “当前配置”`labelMedium`；右侧显示相对更新时间（如“1 小时前”，每 `30 s` 刷新；文件类配置不显示）。
- 内容行：`44 dp` 白色 `18%` 图标块（按配置类型显示白色图标）+ 配置名 `titleLarge` 白色 + 元信息 `bodySmall` 白色 `82%`（仅配置类型，如“订阅 / 文件 / 外部”）。
- 右侧 `48 dp` 触控热区（视觉 `34 dp` 白色 `16%` 圆形按钮）承载更多菜单：更新 / 编辑 / 配置属性 / 删除。
- 订阅信息区（存在时在内容行下方展示，白色文字）：
  - 已用 / 总量：`download > 1` 时显示 `upload + download` 格式化流量；`total > 1` 时格式为“已用 / 总量”（如 `81.07 GiB / 384.00 GiB`）。
  - 用量进度条：`total > 1` 时显示 `5 dp` 圆角条，`used / total` 比例；轨道白色 `22%`，填充纯白。
  - 有效期：`expire > 0` 时显示 `有效期至 yyyy-MM-dd HH:mm:ss` 白色 `78%`。

**其他配置列表（ProfilesGroupCard）**

- 白色 `surfaceCard`、`16 dp` 圆角卡片；卡片内分组标题为“其他配置”（无当前配置时为“配置”），右侧附加交互提示“点击切换”（无当前配置时为“点击启用”）。
- 行最小高度 `56 dp`（实际文件类行按 `8 + 42 + 8 = 58 dp`，有订阅信息时随内容自然增高）；左右内边距：左 `lg`（`16 dp`）、上/下 `sm`（`8 dp`）；点击整行切换为当前配置（`Role.RadioButton`，选中态由置顶主卡承接）。
- 左侧 `42 dp` 圆角 `12 dp` 类型图标块：订阅为 `surfaceSelected` + `accentStrong` 图标，文件/外部为 `surfaceCanvas` + 次要色图标。
- 文本列：
  - 首行：配置名 `titleMedium` 主色（`weight(1f)` 省略），未导入时附“未导入”徽标，右侧显示相对更新时间（如“1 小时前”，每 `30 s` 刷新；文件类配置不显示）。
  - 次行：元信息 `bodySmall` 次要色，仅显示配置类型（“订阅 / 文件 / 外部”），不显示自动更新周期描述。
  - 订阅用量：`download > 1` 时显示 `upload + download`（`total > 1` 时显示“已用 / 总量”）`bodySmall` 主色；`total > 1` 时其下显示 `5 dp` 进度条（轨道 `surfaceCanvas`、填充 `accent`，比例按 `used / total` 截断到 0–1）。
  - 有效期：`expire > 0` 时显示 `有效期至 yyyy-MM-dd HH:mm:ss` 次要色；已过期（`expire < now`）使用 `error`。
- 行尾仅保留 `48 dp` 更多菜单按钮，不显示单选圈；整行点击即切换为当前配置。行分隔线从 `70 dp` 起（`16 + 42 + 12`）。
- 相对更新时间由页面级 `30 s` 计时器驱动，离开页面自动停止。

**导入新配置（ImportActionsCard）**

- 白色卡片内蓝色分组标题“导入新配置”（不使用“导入配置”与页面标题重复）。
- 两个等宽操作瓦片并排（`IntrinsicSize.Min` 等高），间距 `NetClashSpacing.md`（`12 dp`）；瓦片区域左右使用 `lg`（`16 dp`，与「其他配置」行图标块左缘对齐）、上使用 `sm`（`8 dp`）、下使用 `md`（`12 dp`）；标题行底部到瓦片顶部的总间距为 `sectionTitleGap`（`8 dp`）+ `sm`（`8 dp`）= `16 dp`（与设置页一致）。
  - 瓦片：`surfaceCanvas` 底、`14 dp` 圆角、内边距 `12 dp`；顶部 `36 dp` 主色渐变图标块（白色图标），下接标题 `titleSmall` 主色（最多两行），不显示说明性副标题。
  - URL 瓦片：`ic_link`，“从 URL 导入”。
  - 文件瓦片：`ic_file`，“从文件导入”。
- 操作瓦片与列表行在视觉上明确区分，表达“导入动作”而非配置条目。

**通用**

- 顶栏保留“更新全部”（存在可更新订阅时显示）与“添加配置”按钮。
- 切换配置反馈：主卡按配置 uuid 做内容交换（新内容 fadeIn `200 ms` + 上移 `8 dp` `EmphasizedDecelerate`，旧内容 fadeOut `140 ms`，`SizeTransform` 自然过渡高度）；其他配置行按 uuid 列表做 `160 ms` 交叉淡出；点击行同时触发一次轻触觉反馈（`haptics.tick()`）；`LocalReducedMotion` 时均降级为 `80 ms` 淡入淡出。快速切换不弹出遮罩忙碌弹窗（`busy` 持续 `250 ms` 才显示，兼顾拉取/更新等耗时操作）。
- 空状态显示空配置卡片后接导入新配置卡片。
- 导入进度、失败原因沿用弹窗/卡片内状态提示，避免频繁弹窗；与原实现一致。

### 8.4 设置

- 主设置页采用 HubRow + 彩色图标。
- 网络、覆写、内核功能子页采用卡片内分组标题 + DetailRow / SwitchRow。
- 设置值右对齐，可操作的选项使用蓝色，纯说明值使用灰色。
- 主题切换放在独立卡片，并保留实时生效。

### 8.5 实时连接（全屏子页）

- 入口：首页「网络连接 / 实时连接」卡片；整页从右侧滑入（`NetClashDuration.Medium` `EmphasizedDecelerate` + fade）覆盖底部导航，返回/系统返回统一走 `BackHandler` 收起（`PressOut` `EmphasizedAccelerate`）；`LocalReducedMotion` 时降级为 80ms 淡入淡出。
- 数据：Clash 内核 TUN 连接快照（`Clash.queryConnections()` → Go `statistic.DefaultManager`），覆盖连接开启时本机所有经 VPN 的连接；每秒轮询一次（`1000ms`）。**未连接时 Android 无公开权限/API 可枚举全机 socket（`/proc/net/*` 对普通 App 拒绝），显示空状态占位**“连接后可查看实时连接”。
- 顶部固定区（顶部与顶栏下沿齐平：`inner.calculateTopPadding() + pageTop(0 dp)`，与首页/代理等页面一致，标题文字框到首内容约 `20 dp`；固定区底部留 `sm 8 dp` 与列表分隔）：`NetClashTextField` 风格的圆角搜索栏（`surfaceCard` 底、`48 dp` 高、`ic_search` + 占位“搜索主机 / IP / 应用 / 策略组”，匹配主机、目标 IP、端口、包名、应用名、协议、规则与策略组链）；分类筛选 `NetClashSegmentedSelector`（全部 / 直连 / 代理，`surfaceCard` 轨道 + `surfaceSelected` 胶囊 + `accentStrong` 选中字）：**直连**仅显示直连类分组卡片（`DIRECT` 与名称为 `Direct` 的策略组，含 emoji 前缀如「🎯 Direct」），**代理**显示其余策略组卡片，**全部**显示全部分组；摘要行 `bodySmall` 次要色“N 个连接 · ↑ 上传 · ↓ 下载”（随搜索/分类筛选结果变化）。
- 列表：`LazyColumn`（`clipToBounds`，不使用 item key 以免每秒刷新时锚定跳动）；**按策略组分组**——取连接 `chains` 最外层策略组作为组键（`DIRECT` 显示“直连”、`REJECT`/`REJECT-DROP` 显示“拦截”，其余保留原名含 emoji），组内按开始时间降序（新连接在前，避免按流量排序每秒跳动），组间按组名升序（顺序稳定，卡片不跳动）。每组一个不可折叠的 `SettingsSection(dividers = false)`，标题右侧显示连接数（`labelMedium` 次要色），组内行之间 `SettingDivider(startPadding = 62 dp)`。
- 连接行（`heightIn(min = 60 dp)`，左右 `18 dp`，上下 `8 dp`）：左侧 `32 dp` 应用图标（`PackageManager` 解析 `uid`/包名，`foreground()` 自适应图标转 `ImageBitmap`，解析中或失败回退 `surfaceSelected` 圆角块 + `ic_route_outlined`）；中间两行：首行“主机或目标 IP:端口”`titleMedium` 单行省略 + 行尾持续时间 `bodySmall` 次要色（`<60s` 显示 `12s`，`<1h` 显示 `1m 05s`，否则 `1h 02m`），次行“应用名 · TCP/UDP · 最终出口节点（取 `chains` 首项，去 emoji；出口为 `DIRECT` 或单段链路的直连连接不显示）”`bodyMedium` 次要色单行省略；右侧两行右对齐流量 `bodySmall`：`↑ 上传` 次要色、`↓ 下载` 主色文字色。
- 空状态：56dp 圆形 `surfaceCard` 图标 + 标题 `titleMedium` + 说明 `bodyMedium` 次要色，居中显示；未连接、无活跃连接、搜索/筛选无结果分别使用独立文案。列表首末以 8dp/底部留白与固定区分隔，滚动内容裁切在列表边缘内。

## 9. 可访问性与适配

- 所有可点击行最小高度 `48 dp`，推荐 `56–64 dp`。
- 文本与背景对比度至少满足 WCAG AA；次要文本不能浅于实测的 `#82868A`。
- 图标按钮必须提供 `contentDescription`；纯装饰图标设为 `null`。
- 选中、在线、开启、错误等状态不能只依赖颜色。
- 支持 `fontScale` 放大：标题允许换行，行高使用 `heightIn` 而不是固定 `height`。
- 支持 RTL：返回、箭头、Chevron 和图标方向需要自动镜像。
- 支持 TalkBack：整行可点击组件合并语义，避免重复朗读标题和值。
- 底部导航与 FAB 必须使用系统栏 inset，不遮挡手势导航条。
- 在低性能设备上减少阴影、模糊和高成本转场。

## 10. 与现有代码的映射

### 10.1 主题层

| 文件 | 调整方向 |
| --- | --- |
| `ui/theme/Color.kt` | 增加 `surfaceCanvas`、`surfaceCard`、`surfaceFloating`、`surfaceSelected`、`controlOff` 等语义色；评估将冷蓝灰底调整为中性灰 |
| `ui/theme/Type.kt` | 从默认 `Typography()` 改为显式产品字阶 |
| `ui/theme/Spacing.kt` | 增加卡片、行、图标、顶部栏和底部导航尺寸 token |
| `ui/theme/Shape.kt` | 保留 `16 dp` 大圆角，补充图标容器和胶囊尺寸 |
| `ui/theme/Motion.kt` | 保留现有 M3 expressive 弹簧，补充交互场景映射 |

### 10.2 共享组件

| 组件 | 调整方向 |
| --- | --- |
| `SettingsSection.kt` | 支持卡片内标题、无阴影、`16 dp` 圆角、统一分隔线 |
| `SettingRow.kt` | 调整为 `56–64 dp` 行高、可选前置图标、蓝色操作值 |
| `SwitchRow.kt` | 支持标题与副标题、单行 `50 dp` / 双行 `64 dp` 行高、整行切换 |
| `NetClashTopBar.kt` | 居中标题；圆形返回按钮与胶囊操作区 |
| 新增 `HubRow` | 彩色 28dp 图标 + 标题 + 副标题 |
| 新增 `CompactListRow` | 44dp 头像/图标 + 两行文本 + 尾部状态 |
| 新增 `GroupHeader` | 卡片内蓝色分组标题 |
| 新增 `IconTile` | 28dp 渐变圆角图标容器 |

### 10.3 导航壳

| 文件 | 调整方向 |
| --- | --- |
| `ui/NetClashApp.kt` | Compact 导航高度由 `64 dp` 调整为 `56 dp`；页面边距 `12 dp`；导航宽度受 `330 dp` 上限约束 |
| `ui/Destination.kt` | 保持四个一级入口，不因视觉迁移增加导航项 |

## 11. 迁移顺序

### 阶段 1：Token 与主题

- 固化颜色、字阶、间距、形状和动效 token。
- 先切换页面背景、卡片色和主色，不改变业务逻辑。
- 验证浅色、暗色和大字体模式。

### 阶段 2：共享组件

- 实现 `GroupedCard`、`GroupHeader`、`HubRow`、`CompactListRow`、`IconTile`。
- 升级 `SettingRow` 与 `SwitchRow`。
- 统一顶栏按钮和分隔线。

### 阶段 3：导航壳

- 调整悬浮底部导航尺寸、选中态和内容底部留白。
- 检查 Compact、Medium、Expanded 三种宽度。

### 阶段 4：逐页迁移

- 首页 → 代理 → 配置 → 设置 → 设置子页。
- 每页迁移后做一次深色模式、RTL、大字体和 TalkBack 检查。

### 阶段 5：旧页面收口

- 未迁移的 View/XML 页面逐步复用相同颜色和间距。
- 最终移除不再使用的 `design` 页面与资源，避免两套视觉长期分叉。

## 12. 验收清单

- [ ] 页面背景、卡片、悬浮导航和选中态均使用语义色，无散落硬编码颜色。
- [ ] 手机横向页面边距为 `12 dp`，卡片间距为 `12 dp`。
- [ ] 内容卡片圆角为 `16 dp`，默认无可见阴影。
- [ ] 设置中心使用 `28 dp` 彩色功能图标；详情行使用单色图标或无图标。
- [ ] 列表行高不小于 `56 dp`，所有触控目标不小于 `48 dp`。
- [ ] 分组标题位于卡片内部并使用 `accentText`。
- [ ] 分隔线按场景启用：设置中心、摘要行和头像列表默认不用，密集详情表单使用。
- [ ] 使用分隔线时从文本列开始，不在分组标题后和最后一行后绘制分隔线。
- [ ] Switch 整行可点，开启和关闭状态不只靠颜色区分。
- [ ] 底部导航是居中悬浮胶囊，高度 `56 dp`，选中项同时改变背景、图标和文字。
- [ ] 顶部标题居中，返回按钮为白色圆形按钮。
- [ ] 页面在大字体模式下无文本截断或重叠。
- [ ] 暗色模式没有纯黑背景与纯白卡片造成的刺眼对比。
- [ ] 宽屏下内容不被无限拉宽，导航和 FAB 不遮挡内容。
- [ ] 未复制 Telegram Logo、素材或包含个人信息的截图。

## 13. 参考来源

### 官方

- [Telegram Mini Apps Design Guidelines](https://core.telegram.org/bots/webapps#design-guidelines)
- [Telegram Brand Guidelines](https://telegram.org/brand)

### 官方开源客户端

- [Telegram Android](https://github.com/DrKLO/Telegram)
- [Telegram Android Theme.java](https://github.com/DrKLO/Telegram/blob/master/TMessagesProj/src/main/java/org/telegram/ui/ActionBar/Theme.java)
- [Telegram iOS](https://github.com/TelegramMessenger/Telegram-iOS)
- [Telegram Desktop](https://github.com/telegramdesktop/tdesktop)
- [Telegram Web K](https://github.com/morethanwords/tweb)

### 社区灵感

- [Figma Community: Telegram UI Kit](https://www.figma.com/community/search?query=telegram%20ui%20kit)
- [Dribbble: Telegram](https://dribbble.com/search/telegram)
- [Behance: Telegram](https://www.behance.net/search/projects?search=telegram)

社区资源只用于构图和组件拆分参考，不作为官方规范或授权来源。
