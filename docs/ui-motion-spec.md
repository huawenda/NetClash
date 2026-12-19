# NetClash 动效系统方案

> 版本：v1.0  
> 日期：2026-12-19  
> 分支：`feat/compose-ui`  
> 关联文档：[UI 设计规范](./ui-design-spec.md)（§4.5 动效）、[UI 迁移进度](./ui-migration-progress.md)  
> 状态：**方案待评审，尚未实施**

## 1. 目标与范围

### 1.1 目标

在现有 Telegram-inspired Compose 视觉体系上，建立一套**统一、克制、可达、可关**的动效系统，解决当前“只有个别控件有动效、大多数状态变化都是瞬切”的问题，让界面在以下维度保持一致：

- **可理解**：状态变化（选中、开关、弹窗、加载、层级切换）有稳定的空间与因果表达。
- **可感知但不打扰**：动效短、轻、可打断，不成为操作门槛。
- **全盘一致**：共用一套 Token、曲线与组件配方，不再各页面各写一套 `spring` / `tween`。
- **可关闭**：遵循系统“移除动画/动画缩放”设置，必要时降级为淡入或直接切换。
- **性能可控**：只动低成本属性，高频数据不逐条动画。

### 1.2 范围

**包含**

- Compose 导航壳（底部悬浮导航、宽屏 Rail、Tab 内容切换）。
- 共享组件（Switch、顶栏按钮、Dialog、Dropdown、TextField、列表项、加载与空状态）。
- 所有 Compose 页面内的状态变化、弹层、遮罩、列表增删重排、滚动反馈。
- 触感反馈（Haptic）与动效的配合。
- 系统“减少动画”降级策略、性能预算与验收方法。

**不包含**

- Telegram 像素级复刻、复杂 Lottie / 插画 / 共享元素转场。
- Activity 级系统转场改造（见 §6.13，明确保留系统默认）。
- 启动页、开屏动画（当前无该场景）。
- Android 14+ Predictive Back 适配（后续单独立项）。

### 1.3 设计定位

延续 `docs/ui-design-spec.md` 的原则：**借鉴 Telegram 的节奏，不复刻其素材**。本方案只定义运动规律与组件配方，不改变 NetClash 现有配色、卡片与字阶体系。

---

## 2. 现状盘点

### 2.1 已有动效清单

| 位置 | 现有实现 | 评价 |
| --- | --- | --- |
| `ui/theme/Motion.kt` | 6 个 M3E expressive spring（`defaultSpatial`、`fastSpatial`、`slowSpatial`、`defaultEffects`、`fastEffects`、`slowEffects`），注释声明与 material3 1.5.0 `MotionScheme.expressive()` 对齐 | 方向正确，但只有 spring，没有时长、缓动、语义配方、减少动效策略 |
| `ui/NetClashApp.kt` 底部导航 | `Animatable` 驱动选中胶囊左右边；按左右移动方向分配 `defaultSpatial` / `fastSpatial`；按压时胶囊 `scale 0.92`、选中项内容 `alpha 0.6`、指示器与文字颜色过渡；标签宽度用 `TextMeasurer` 自适应 | 现有质量最高的动效，但存在按压目标错位（见 §2.2） |
| `ui/components/NetClashSwitch.kt` | 轨道颜色 + 滑块位移均用 `fastEffectsSpec()` | 滑块位移应使用 spatial spring；无按压反馈 |
| `ui/home/HomeScreen.kt` | 再次点击当前 Tab 时 `scrollState.animateScrollTo(0)` | 仅首页接入了回顶；未指定曲线/时长 |
| 组件默认动效 | M3 `AlertDialog`、`DropdownMenu`、`Snackbar`、`CircularProgressIndicator`、`LinearProgressIndicator`、`WideNavigationRail` 展开/收起、`RadioButton`、`clickable/selectable/toggleable` 默认 ripple | 可用但风格不统一；条件组合的 Dialog 缺少可控退场 |
| 系统级 | 各子页 Activity 使用系统默认窗口转场 | 保留，不改造 |

### 2.2 问题与缺口

**A. 导航与页面切换**

1. `NetClashApp.ScreenFor` 用 `when` 直接切换 Tab，内容瞬切。无方向感、无页面间连续性。
2. 没有 `SaveableStateHolder`，Tab 离开组合后各页的滚动位置、搜索展开等局部状态会丢失（`ViewModel` 仍在，但 `rememberScrollState` 等 `remember` 状态随组合销毁）。
3. 图标选中/未选中是两套 drawable，切换为硬替换，仅颜色在动画。
4. 按压反馈错位：`indicatorScale` 只看 `pressedDestination != null`，按任意未选中 Tab 时缩放的是“当前选中胶囊”，而不是被按下的目标。

**B. 通用控件**

5. 顶栏操作加载态 `loading` 在 `Icon` 与 `CircularProgressIndicator` 间硬切；操作胶囊出现/消失无过渡。
6. 返回按钮点击区域为 48dp 外框、悬浮表面为 46dp，按压缩放与 ripple 边界不统一，缺少按压态动效。
7. Switch 滑块位移用了 effects spring（非空间弹簧），且行按压时滑块无反馈。
8. 多处禁用态用 `.alpha(if (enabled) 1f else 0.38f)` 直接跳变。

**C. 弹层与遮罩**

9. `NetClashDialog` 已重做为自绘 Dialog 卡片（居中标题、分栏操作栏、填充式输入框），但各页面仍以 `if (state.showXxx)` 条件组合，退场无动画，关闭时瞬灭。
10. `ProfilesScreen.BusyDialog` 已抽为公共 `NetClashBusyDialog` 统一样式，但仍为普通 Dialog 无显式过渡；其余忙碌遮罩（`CreatingOverlay`、`ProcessingOverlay`、`ExportProgressOverlay`）仍为条件渲染瞬现瞬灭。
11. 忙碌文案（如进度文本）变化硬切。

**D. 列表与状态切换**

12. 所有 `LazyColumn` / `LazyVerticalGrid` 均未使用 `Modifier.animateItem`，增删、排序、重排全部瞬跳。
13. `loading → content → empty` 普遍是 `when` / `if` 硬切（日志列表、文件管理、分应用代理、外部资源、日志详情等）。
14. 文件目录进入/返回时列表与标题瞬切，没有前进/后退方向。

**E. 页面细节**

15. 代理页 `ModeSelector` 选中白底瞬移；无滑动指示器。
16. 代理节点选中态勾选、背景、文字颜色瞬变；列表/网格视图切换瞬切；排序重排瞬跳；排序/分组下拉触发箭头不旋转。
17. `ScrollEdgeFades` 上/下边缘渐隐条件渲染，瞬现瞬灭。
18. 分应用代理搜索栏条件渲染瞬现瞬灭；应用图标占位块 → 图标硬切。
19. 文件管理忙碌 `LinearProgressIndicator` 插在布局流里，出现时推动内容跳动。
20. 实时日志新消息逐条出现（保持不逐条动画是对的），但加载→内容→空状态硬切；无“回到底部”提示。
21. 外部资源更新按钮图标 ↔ 进度圈硬切。
22. 主题切换（`NetClashTheme` 替换 palette）整页颜色瞬变，无过渡。

**F. 体系与质量**

23. 无“减少动效/动画缩放为 0”的显式降级设计；Compose 会按系统缩放压短时长，但空间位移、弹簧回弹、列表动画会直接变成“瞬移”或仍保留位移意图，缺少统一策略。
24. 无共享动画封装，后续每个页面自行写 `AnimatedVisibility` / `Crossfade` 容易再次分裂。
25. `app/build.gradle.kts` 未显式声明 `androidx.compose.animation`（目前经 foundation/material3 传递可用）；正式引入 `AnimatedContent` / `AnimatedVisibility` / `animateItem` 前应显式加入依赖，避免版本漂移。

---

## 3. 动效原则

1. **先解释状态，再表达情绪**  
   选中、开启、加载、错误、层级变化优先；纯装饰动效一律不加。
2. **短、轻、可打断**  
   功能反馈 90–200ms，页面级过渡不超过 250ms；弹簧运动必须允许新输入立即打断，不排队。
3. **空间连续**  
   Tab 切换按导航序号方向位移；文件目录按层级前进/后退方向位移；弹层从触发锚点或底部生长；返回与前进方向相反。
4. **高频数据不动**  
   流量数值、日志流新消息、延迟批量刷新、每分钟更新的“x 分钟前”、搜索逐字过滤——这些只更新内容，不做逐项动画。
5. **不阻塞操作**  
   任何动画期间控件仍可点击、滚动；不以动画完成回调作为状态推进前提。
6. **触感与视觉同帧**  
   选中 Tab、切换模式、开关切换等与 `haptics.tick()` 对齐在同一交互帧；滚动、动画过程不触发震动。
7. **只动便宜属性**  
   优先 `graphicsLayer` / `drawBehind`（draw 阶段）→ alpha/translation/scale → 颜色 → 尺寸；避免大范围布局尺寸动画。
8. **可关闭、可降级**  
   系统关闭动画时：位移/缩放/回弹全部取消，仅保留 ≤100ms 淡入或直接切换；进度指示器属于必要状态，保留。
9. **状态不只靠动画或颜色**  
   选中/开启/错误必须同时有图标、位置、文案或语义变化；TalkBack 不朗读装饰性动画。

---

## 4. 动效 Token 体系

### 4.1 时长 Token（`NetClashDuration`）

| Token | 值 | 用途 |
| --- | --- | --- |
| `PressIn` | 90ms | 按压缩放/压下 |
| `PressOut` | 140ms | 按压释放回弹 |
| `Micro` | 120ms | 勾选、色值、图标切换、小徽标 |
| `Short` | 160ms | 状态切换、边缘渐隐、列表项淡入淡出、进度条出现 |
| `Medium` | 200ms | 弹窗入场、遮罩、模式选择指示器、列表重排 |
| `Long` | 240ms | 页面/Tab 入场、搜索栏展开 |
| `ScrollToTop` | 280ms | 再次点击当前 Tab 回顶（滚动属于长距离运动） |
| `Theme` | 200ms | 主题切换交叉淡出（对齐设计规范 180–240ms） |

约定：任何单次入场动画不超过 `250ms`；退场通常比入场快（约 60%–75%）。

### 4.2 缓动曲线（`NetClashEasing`）

| Token | 定义 | 用途 |
| --- | --- | --- |
| `Standard` | `CubicBezierEasing(0.2f, 0f, 0f, 1f)` | 对称过渡：交叉淡出、颜色、指示器位移 |
| `EmphasizedDecelerate` | `CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)` | 入场：页面、弹窗、展开 |
| `EmphasizedAccelerate` | `CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)` | 退场：关闭、收起 |
| `Linear` | `LinearEasing` | 仅用于进度类旋转/连续运动 |

### 4.3 弹簧规格（保留并语义化）

沿用 `NetClashMotion` 的 6 个规格，取值保持与 M3E `MotionScheme.expressive()` 一致：

| 规格 | 参数 | 语义用途 |
| --- | --- | --- |
| `fastSpatialSpec` | damping 0.6 / stiffness 800 | 按压回弹、导航指示器尾边、Switch 滑块、小控件位置 |
| `defaultSpatialSpec` | damping 0.8 / stiffness 380 | 导航指示器头边、滑动指示器、展开收起 |
| `slowSpatialSpec` | damping 0.8 / stiffness 200 | 少用：大面积/远距离位移 |
| `fastEffectsSpec` | damping 1 / stiffness 3800 | 小范围颜色、alpha、图标着色 |
| `defaultEffectsSpec` | damping 1 / stiffness 1600 | 卡片/背景/文字颜色 |
| `slowEffectsSpec` | damping 1 / stiffness 800 | 少用：大面积颜色（主题相关色块） |

规则：**位置/尺寸变化用 spatial；颜色/透明度用 effects**。禁止再用 effects spring 驱动位移（修正 Switch 现状）。后续升级 material3 1.5 时可整体替换为 `MaterialTheme.motionScheme`，对外 API 不变。

### 4.4 语义配方总表

| 场景 | 属性与规格 | 减少动效时 |
| --- | --- | --- |
| 按压反馈（行/卡片） | 默认 bounded ripple，立即触发，无缩放 | 保留 ripple |
| 按压反馈（悬浮圆按钮/胶囊/导航项） | `scale 0.96`（导航 0.94），`PressIn 90ms` 压下、`PressOut 140ms` 释放；导航项内容 `alpha 0.6` | 取消缩放，保留 alpha |
| 颜色/着色状态变化 | `fastEffectsSpec` 或 `tween(150, Standard)` | 保留（≤100ms） |
| 开关切换 | 轨道色 `fastEffectsSpec`；滑块 `fastSpatialSpec`；总感知 160–200ms | 位置直接切换，颜色 ≤100ms |
| 勾选/徽标出现 | 图标 `scale 0.7→1` + `alpha 0→1`，`tween(140, EmphasizedDecelerate)` | 仅淡入 ≤80ms 或直接显示 |
| 滑动选中指示器（导航/分段） | 头边 `defaultSpatialSpec`，尾边 `fastSpatialSpec`，按移动方向非对称；`drawBehind` 绘制 | 直接落位，颜色 ≤80ms |
| 内容状态互换（加载↔内容↔空） | `AnimatedContent` 交叉淡出 `tween(160, Standard)`，带 4dp 轻微上移可选 | 直接切换或 80ms 淡入 |
| 列表项增删/重排 | `animateItem(placementSpec = spring(0.8, 380), fadeIn/Out = tween(160))` | 位置直接跳转，无淡入 |
| 弹窗入场/退场 | 遮罩 alpha `180ms Standard`；卡片 alpha + `scale 0.96→1` + `translateY 8dp→0`，`200ms EmphasizedDecelerate`；退场 `140ms EmphasizedAccelerate` 反向至 `scale 0.98`、`alpha 0` | 仅 ≤100ms 淡入/直接切换 |
| 下拉菜单 | 使用 M3 默认锚点缩放+淡入（约 120–160ms），不另叠加动画 | 直接显示 |
| 忙碌遮罩/对话框 | 遮罩 `alpha 0→1` 160ms；卡片 `fade + scale 0.96→1` 180ms；文案切换 `Crossfade 120ms` | 直接显示，文案不淡入 |
| 线性进度条出现（忙碌条） | 覆盖在内容顶部的 2dp 进度条 `alpha 0→1` 160ms，不推挤布局 | 直接显示 |
| 滚动边缘渐隐 | `alpha 0→1` / `1→0`，`tween(160, Standard)` | 直接显隐 |
| 搜索栏展开/收起 | `expandVertically(expandFrom = Top) + fadeIn`，`tween(200, EmphasizedDecelerate)`；收起 `160ms EmphasizedAccelerate` | 直接展开/收起 |
| 目录前进/后退 | 新目录 `alpha 0→1 + translateX ±12dp→0`（前进从左/后退从右，方向按层级）；出 `alpha→0 + translateX ∓8dp`；200ms / 140ms | 仅 80ms 淡入 |
| Tab 切换 | 按序号方向：入场 `fadeIn + translateX 12dp→0` 200ms；退场 `fadeOut + translateX 0→-8dp` 140ms；`clip = false` | 直接切换或 80ms 淡入；不位移 |
| 回顶 | `animateScrollTo(0)`，`tween(280, Standard)`；已在顶部则不执行 | 直接到顶 |
| 主题切换 | 捕获当前界面快照，切换后覆盖层 `alpha 1→0` `tween(200, Standard)`（见 §6.7） | 直接切换 |
| 顶栏图标切换/加载 | `Crossfade 120ms`；禁用态 alpha `tween(150)` | 直接切换 |

### 4.5 减少动效（Reduced Motion）

**检测**：在根 Activity / `NetClashTheme` 读取 `Settings.Global.ANIMATOR_DURATION_SCALE`，值为 `0f` 时视为“移除动画”；同时监听 `onResume` 刷新（用户可能在系统设置中切换后返回）。通过 `LocalReducedMotion` 向下提供。  
Compose 自身会按 `MotionDurationScale` 缩放时长，但本方案仍显式降级空间运动，保证语义清晰。

**降级规则**

- 位移、缩放、弹簧回弹：取消；改为直接切换或 80–100ms 淡入。
- 列表项重排/淡入：取消；位置直接更新。
- 弹窗/遮罩：直接显示，或 ≤100ms 淡入，无缩放。
- 页面/Tab 切换：直接切换，无滑动。
- 主题切换：直接切换，不生成快照、不淡出。
- 进度指示器：保留（必要状态反馈），但不再附加缩放/弹入。
- 触感反馈：不受影响，保持原逻辑。
- 所有循环/装饰类动画：本方案不引入；若未来引入，必须受 `LocalReducedMotion` 控制。

系统动画缩放为 `0.5x` 时不特殊处理，由 Compose `MotionDurationScale` 自然缩短。

---

## 5. 基础设施与 API 设计

### 5.1 文件组织

```text
app/src/main/java/com/github/kr328/clash/ui/theme/Motion.kt     # Token + 规格 + 缓动（扩展）
app/src/main/java/com/github/kr328/clash/ui/components/motion/
├─ NetClashPress.kt            # 按压缩放/按压层
├─ NetClashSlidingIndicator.kt # 滑动指示器（导航胶囊 / 模式分段共用）
├─ NetClashContentSwap.kt      # 状态切换 / 页面切换预设
├─ NetClashAnimatedVisibility.kt # 展开/淡入预设
├─ NetClashListItemMotion.kt   # animateItem 预设
└─ NetClashDialogHost.kt       # 统一弹窗/忙碌遮罩进出场
```

### 5.2 `Motion.kt` 扩展示意

```kotlin
object NetClashDuration {
    const val PressIn = 90
    const val PressOut = 140
    const val Micro = 120
    const val Short = 160
    const val Medium = 200
    const val Long = 240
    const val ScrollToTop = 280
    const val Theme = 200
}

object NetClashEasing {
    val Standard = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    val EmphasizedAccelerate = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)
    val Linear = LinearEasing
}

// 保留现有 6 个 spring，并补充 tween 助手
object NetClashMotion {
    // ...现有 spatial / effects specs 不变...

    fun <T> standardTween(durationMillis: Int = NetClashDuration.Medium): TweenSpec<T> =
        tween(durationMillis, easing = NetClashEasing.Standard)

    fun <T> enterTween(durationMillis: Int = NetClashDuration.Medium): TweenSpec<T> =
        tween(durationMillis, easing = NetClashEasing.EmphasizedDecelerate)

    fun <T> exitTween(durationMillis: Int = NetClashDuration.PressOut): TweenSpec<T> =
        tween(durationMillis, easing = NetClashEasing.EmphasizedAccelerate)
}

val LocalReducedMotion = compositionLocalOf { false }
```

### 5.3 共享封装约定

| 封装 | 职责 | 关键要求 |
| --- | --- | --- |
| `Modifier.netClashPressScale(interactionSource, enabled, pressedScale = 0.96f)` | 悬浮按钮/胶囊/导航项按压 | 使用 `graphicsLayer { scaleX = ...; scaleY = ... }`；读取 `LocalReducedMotion` 时跳过缩放 |
| `NetClashSlidingIndicator` | 分段选择器与底部导航共用 | 输入 item 位置与宽度；`drawBehind` 绘制；左右边用不同 spatial 规格；只重绘不重组 |
| `NetClashContentSwap(targetKey, direction?, content)` | loading/content/empty 与 Tab 切换 | 基于 `AnimatedContent`；支持 `direction`（-1/0/+1）；`SizeTransform(clip = false)`；`LocalReducedMotion` 时退化为直接切换/淡入 |
| `NetClashAnimatedVisibility` 预设 | 搜索栏、错误文案、进度条 | 默认入场 `fadeIn + expandVertically`，退场 `fadeOut + shrinkVertically` |
| `Modifier.netClashListItemMotion(enabled = true)` | 列表增删重排 | 包装 `animateItem`；批量筛选/排序只保留 `placementSpec`，禁用淡入避免整屏闪烁 |
| `NetClashDialogHost` / `NetClashBusyOverlay` | 统一弹窗与遮罩 | 两阶段退出：先播放退场再移除内容；遮罩与卡片分开动画；不拦截无关输入（忙碌态除外，业务需要） |

### 5.4 依赖

在 `gradle/libs.versions.toml` 增加 `androidx-compose-animation = { module = "androidx.compose.animation:animation", version.ref = "compose" }`，并在 `app/build.gradle.kts` 显式 `implementation`，避免依赖传递路径变化导致编译失败。

### 5.5 `Reset/清理` 约定

- 页面内动画不得使用无限循环（除进度指示器）。
- 页面离开组合后动画自动取消，不另写 `while` 循环。
- 同一元素不要叠加两层淡入（如外层 `AnimatedContent` 内再对首屏内容做淡入）。

---

## 6. 分模块动效规格

### 6.1 导航壳（`ui/NetClashApp.kt`）

**底部悬浮导航（Compact）**

- 选中胶囊：保持现有左右 `Animatable` 与方向非对称规格；指示器颜色切换 `160ms`，选中/未选中图标与文字颜色 `fastEffectsSpec`。
- 修复按压目标：只有按下的项是当前选中项时才缩放胶囊；按未选中项时只对**该项内容**做 `alpha 0.6` 反馈（选中切换在点击时立即发生）。
- 图标选中/未选中两套 drawable：用 `Crossfade` 或 `AnimatedContent` 做 `120ms` 图标交叉淡出，替换硬切换。
- 选中时 `haptics.tick()` 与指示器启动同帧（现有逻辑保留）。
- `BottomNavigationScrim` 静态即可，不做动效（避免滚动时产生闪烁带）。
- 导航项保持 `indication = null` 的自定义按压，但需保证 `Role.Tab` 与 `selected` 语义不变。

**Tab 内容切换**

- 在 `ScreenFor` 外层使用 `rememberSaveableStateHolder()`，以 `destination.name` 作为 `SaveableStateProvider` key，保留各 Tab 的滚动位置与临时状态。
- 使用 `NetClashContentSwap`（`AnimatedContent`）：
  - 方向 = 新序号 - 旧序号（仅取符号）。
  - 入场：`alpha 0→1`、`translationX 12dp→0`，`200ms EmphasizedDecelerate`。
  - 退场：`alpha 1→0`、`translationX 0→-8dp`，`140ms EmphasizedAccelerate`。
  - `SizeTransform(clip = false)`；根背景保持 `surface`，避免透明闪底。
  - 减少动效：无位移，80ms 淡入或直接切换。
- 再次点击当前 Tab：不触发内容切换，仅 `scrollState.animateScrollTo(0)`（首页现有逻辑改为 `tween(280, Standard)`；后续可推广到配置、代理列表）。
- 若实测出现中端设备掉帧或内存峰值，回退为**纯淡入/淡出 160ms、无位移**（决策见 §10）。

**宽屏 Rail**

- 沿用 M3 `WideNavigationRail` 自带展开/收起动画，不再叠加自定义动画。
- 切换 Tab 时内容区仍走上述 `NetClashContentSwap`；Rail 自身图标切换由 M3 处理。
- Compact ↔ Medium 尺寸变化不做自定义过渡，交给系统窗口重组（避免尺寸切换动画与导航形态切换冲突）。

### 6.2 顶栏与通用按钮（`NetClashTopBar.kt`）

- 返回按钮 / 右侧操作：
  - 增加 `netClashPressScale`：按压缩放 `0.94`，`PressIn 90ms` / `PressOut 140ms`。
  - 按压反馈（ripple）边界收敛到 46dp 按钮本体；外层 48dp 只承担触控热区，避免 ripple 超出悬浮表面边缘。
  - 禁用态 alpha 用 `animateFloatAsState`（150ms），不再瞬变。
- 操作加载态（`NetClashTopBarAction`）：`Icon` ↔ `CircularProgressIndicator` 用 `Crossfade 120ms`；加载中保持按钮尺寸不变。
- 操作胶囊：`actions` 出现/消失时用 `AnimatedVisibility(fadeIn + scaleIn 0.96→1, 160ms)`；加载态切换不改变胶囊宽度（单按钮 42dp 槽位固定）。
- 标题：同页内标题变化（如文件目录）用 `Crossfade 160ms`，保持居中与单行省略约束。
- 顶栏渐隐遮罩保持静态；不影响滚动内容穿透。

### 6.3 通用组件（`ui/components/`）

**Switch（`NetClashSwitch.kt`）**

- 轨道颜色：`fastEffectsSpec`（保留）。
- 滑块位移：改为 `fastSpatialSpec`（160–200ms 感知，轻微回弹）。
- 可选打磨：按下时滑块由 16dp 拉伸到 18dp（`fastSpatialSpec`，释放恢复）；需要从 `SwitchRow` 传入 `interactionSource`。
- 禁用态透明度用 `animateFloatAsState(150ms)`。
- 整行 `toggleable` 保留；切换时 `haptics.tick()` 可加在 Row 的 `onValueChange` 中。

**设置行（`SettingRow` / `SwitchRow` / `DetailRow` / `HubRow` / `SummaryRow`）**

- 保持默认 bounded ripple，立即触发；不添加按压缩放（符合设计规范 §4.5“行/卡片按压不做明显缩放”）。
- 选中/开启/禁用相关的容器与文字颜色全部走 `animateColorAsState`（150–200ms）。
- `HubRow` 禁用态 alpha 动画化；trailing Switch 走统一 Switch 动效。
- 列表行不做入场错峰动画（避免进入页面时整屏漂移）。

**Dialog / 弹窗**

- 统一由 `NetClashDialog`（内部改用 `NetClashDialogHost`）承载，所有页面不直接使用 `AlertDialog` / `Dialog`。
- 入场：遮罩 180ms `Standard`；卡片 `alpha 0→1`、`scale 0.96→1`、`translateY 8dp→0`，200ms `EmphasizedDecelerate`。
- 退场：需完整播放后再移除（条件组合的弹窗由 Host 内部持有可见状态）；140ms `EmphasizedAccelerate`，`alpha→0`、`scale→0.98`。
- 忙碌对话框（`ProfilesScreen.BusyDialog` 抽为公共 `NetClashBusyDialog`）：与普通弹窗同一入场规格；进度文案变化 `Crossfade 120ms`；不可点击外部/返回，保持现有行为。
- `RadioOptionDialog`、`TextInputDialog`、`ListInputDialog`、`OptionDialog`、`ThemeDialog` 等复用统一 Host 动效，不各自实现。

**Dropdown 菜单（`NetClashDropdownMenu.kt`）**

- 继续使用 M3 `DropdownMenu` 自带锚点缩放+淡入；不叠加自定义动画。
- 触发按钮若带箭头（分组选择、排序等），箭头随展开旋转 `0°→180°`，`180ms Standard`。
- 菜单项内勾选图标 `Crossfade 120ms`；禁用项透明度保持 38%。

**TextField（`NetClashTextField.kt`）**

- 聚焦描边颜色 `150ms`；错误状态描边/辅助文案颜色 `120ms`。
- 错误提示出现/消失使用 `AnimatedVisibility(fade + expandVertically, 140ms)`，避免弹跳。
- 光标闪烁沿用系统默认。

**加载 / 空状态 / 进度**

- 新增公共 `NetClashContentSwap` 用于所有 `loading → content → empty`，统一 `fade 160ms`。
- `LinearProgressIndicator` 忙碌条改为覆盖在内容顶部（2dp），出现/消失 `alpha 160ms`，**不参与布局推挤**。
- `CircularProgressIndicator` 尺寸与位置保持稳定，跨状态切换不缩放。

### 6.4 首页（`ui/home/HomeScreen.kt`）

- 连接状态切换：
  - 状态图标容器底色、图标着色、按钮容器色/文字色：`animateColorAsState`，200ms `Standard`。
  - 按钮文案切换用 `Crossfade 150ms`；高度固定 `52dp`，防止宽度/高度跳动。
  - `state.busy` 时在按钮内显示 16dp 进度圈 + 文案（“连接中…”），露出进度反馈；需新增一条字符串；无进度体系时至少禁用态 alpha 过渡。
- 流量卡片：数值每秒变化，**不对数字做动画**；仅“运行中/未运行”引起的颜色变化做 200ms 过渡。
- 回顶：`LaunchedEffect(scrollToTopTick)` 内 `animateScrollTo(0)` 使用 `tween(280, Standard)`；已在顶部直接跳过。
- Snackbar 沿用 M3 默认进出场，位置保持悬浮导航上方。

### 6.5 代理页（`ui/proxy/ProxyScreen.kt`）

- 初始 `loading → 内容`：内容区 `alpha 0→1` 160ms；避免加载完成瞬间的空白硬切；顶部操作与卡片不位移。
- 模式选择器（`ModeSelector`）：改用 `NetClashSlidingIndicator`：
  - 白色选中胶囊在三个分段间滑动，`defaultSpatialSpec` 头边 / `fastSpatialSpec` 尾边（或统一 200ms `Standard` 更克制的方案二选一，实测后定）。
  - 文字颜色 `150ms`；切换时 `haptics.tick()`。
  - 禁用态 alpha 动画化 150ms。
- 分组选择器：选中文本颜色 `150ms`；`ic_expand_more` 随菜单展开旋转 `180ms`。
- 节点列表 / 网格视图切换：
  - 外层用 `NetClashContentSwap`（key = `compactNodes`），交叉淡出 180ms；**不做尺寸变换动画**，避免 Card 高度跳变。
  - 切换后滚动位置归零逻辑保留（现有 `LaunchedEffect`）。
- 节点选中态：
  - 行/磁贴背景、标题颜色 `animateColorAsState` 150ms。
  - 选中勾选图标 `scale 0.7→1 + fade` 140ms；取消选中直接淡出 100ms。
  - 延迟徽标：无有效延迟时仍直接省略（不放占位）；数据批量刷新时**只让徽标底色随等级变色过渡**，数字文本不逐项动画。
- 排序变更：列表项使用 `Modifier.animateItem(placementSpec = spring(0.8f, 380f), fadeInSpec = null, fadeOutSpec = null)`，只做位置平滑，避免整屏淡入。
- 分组切换：列表内容整体替换，不加逐项动画；保留滚动归零与 `selectedGroup` 的加载过渡；总时长控制在 180ms 内。
- `ScrollEdgeFades`：改为始终绘制、用 `animateFloatAsState(alpha)` 160ms 过渡，不再条件挂载/卸载；顶部同样逻辑可选补齐。
- 顶栏“测试延迟”：加载态图标 ↔ 进度圈 `Crossfade 120ms`，尺寸固定 24dp；测试中禁用其他操作的状态色走统一动画。
- 视图切换按钮（`NodeViewToggle`）：标签/图标 `Crossfade 120ms`；按钮本身 ripple 保留。

### 6.6 配置页（`ui/profiles/ProfilesScreen.kt`）

- 配置列表：
  - 列表项使用 `Modifier.animateItem()`：增删、导入、更新完成后重排 200ms，淡入/淡出 160ms；首次进入不做错峰。
  - 当前配置的容器色、文字色、图标着色 `animateColorAsState` 160ms；“当前”徽标 `fade + scale 0.9→1` 140ms。
- 操作按钮（更新/编辑等）：禁用态 alpha 过渡 150ms；按压保留 ripple。
- 各个弹窗（添加方式、URL、编辑、删除确认）：统一走 `NetClashDialogHost`，入场/退场按 §6.3。
- 忙碌对话框：统一 `NetClashBusyDialog`；`progressText` 变化 `Crossfade 120ms`，文案长度变化不引起对话框宽度抖动（`widthIn(min = 240dp)`）。
- 列表菜单按钮：ripple + 菜单 M3 默认动效。

### 6.7 设置主页、子页与主题

**设置主页（`SettingsScreen.kt`）**

- `HubRow` 入口：ripple 保持；彩色图标不随按压缩放；禁用态 alpha 过渡。
- 子页入口跳转属于系统 Activity 转场，不在本方案内（见 §6.13）。

**设置子页（网络、覆写、内核功能、应用设置）**

- Switch 统一规格；选择行点击打开 `NetClashDialog` 选项；被选值文字颜色 `150ms`。
- 开关切换后联动禁用的其它行：alpha `animateFloatAsState(150ms)`。
- 内核功能等长列表不做入场动画。

**主题切换（`NetClashTheme` / `ComposeMainActivity`）**

- 目标：切换深/浅色时颜色过渡 180–240ms，且**不丢失页面状态**、不产生整树双份组合的卡顿。
- 推荐方案（v1）：**快照淡出**
  1. 用户确认主题后，先把当前根 View 绘制到一张 `Bitmap`（可降采样到 1/2 分辨率，减少内存峰值）。
  2. 应用新 `darkTheme`，界面立即以新主题渲染。
  3. 在根布局叠加 `Image(bitmap.asImageBitmap())`，`alpha 1→0`，`tween(200, Standard)`；结束后移除叠加层并释放 bitmap。
  4. 若动画期间再次切换：丢弃未完成旧快照，重新捕获当前画面即可（不叠加多个）。
  5. `LocalReducedMotion` 时不捕获、直接切换。
  6. 系统自动主题变化（`DarkMode.Auto` 跟随系统）也走同一路径。
- 备选：`Crossfade(targetState = darkTheme)` 整树双组合——会重置滚动/弹窗状态且开销大，**不推荐**；仅在页面状态全部提升后可重新评估。
- 主题弹窗关闭与快照过渡的时序：先触发主题切换，弹窗退场（140ms）与快照淡出（200ms）自然重叠，避免停留等待。

**应用设置（`AppSettingsScreen.kt`）**

- 隐藏图标 / 从最近任务隐藏等 Switch 统一动效；切换“从最近任务隐藏”立即生效，无额外过渡。
- 服务运行中禁用的“显示流量”行 alpha 过渡。

### 6.8 日志页与实时日志（`logs/`）

**日志列表（`LogsScreen.kt`）**

- `loading → 有记录 / 空状态`：`NetClashContentSwap` 160ms。
- 删除确认弹窗走统一 Dialog 动效；删除全部后列表项消失与空状态淡入：列表动画关闭、由内容交叉淡出接管（160ms）。
- 操作入口卡与列表卡不做入场漂移。

**日志详情（`LogcatScreen.kt` file 模式）**

- `loading → 内容 / 空状态`：`NetClashContentSwap` 160ms。
- 导出进度遮罩：`alpha 160ms` 淡入淡出；进度条沿用 M3 默认，不缩放。
- 删除确认弹窗统一；删除成功后返回上一页（系统转场）。

**实时日志（`LogcatScreen.kt` streaming 模式）**

- **不**为新消息逐条添加入场动画；仅列表增量追加，保持尾部稳定。
- 加载态 → 首条消息 / 空状态：160ms 交叉淡出。
- 自动跟随尾部保持 `scrollToItem(lastIndex)` 瞬时滚动，避免高频追加时动画堆积抖动。
- 用户上滑停止跟随后，可选增强（P2）：底部悬浮“回到底部”胶囊，出现/消失 `fade + slideY 8dp` 160ms；点击瞬时回底并恢复跟随 + `haptics.tick()`。需新增字符串与状态，列为可选。
- “停止记录”按钮按压反馈统一；跳转日志列表前无额外动画。

### 6.9 文件管理页（`ui/files/FilesScreen.kt`）

- 目录切换：
  - 以当前路径（或层级深度）为 key 使用 `NetClashContentSwap`；前进方向位移 `±12dp`，返回反向；入场 200ms、退场 140ms。
  - 顶栏标题用 `Crossfade 160ms` 对齐目录切换；返回按钮仍走系统返回。
  - 切换中保留加载/空状态统一过渡；离开目录的旧列表在 140ms 后释放。
- 列表项：重命名/删除后的列表更新用 `animateItem`（placement + fade 160ms）；根目录固定项不做动画。
- 忙碌进度：`state.busy` 进度条改为顶部覆盖 2dp，`alpha 160ms`，不推挤列表；按钮禁用态 alpha 过渡。
- 重命名/新建文件弹窗：错误文案 `AnimatedVisibility 140ms`；输入框错误色 `120ms`；确认按钮禁用态颜色过渡。
- 文件操作菜单：M3 下拉默认；操作后 Snackbar 默认。
- 加载占位 → 列表/空状态：160ms 交叉淡出。

### 6.10 分应用代理页（`ui/access/AccessControlScreen.kt`）

- 搜索栏：
  - `state.searchActive` 切换使用 `AnimatedVisibility(fade + expandVertically, 200ms)`；顶栏搜索/关闭图标 `Crossfade 120ms`。
  - 展开后请求焦点与键盘的时机放在展开动画同帧或之后，避免布局抖动；收起时先清焦点。
- 列表过滤：不逐项动画；输入即过滤。可选在查询变化的列表容器上不加任何过渡，保证输入跟手。
- 全选 / 清除 / 反选 / 排序：
  - 行选中态颜色与勾选图标 `140–160ms`；排序重排用 `animateItem(placementSpec only)`，不做整屏淡入。
  - 排序/更多菜单沿用 M3 下拉；菜单项单选勾选 `Crossfade 120ms`。
- 图标加载（`AppRow`）：
  - 占位浅色方块 → 真实图标使用 `Crossfade 140ms`；缓存命中时直接显示，不播放。
- 离开保存与重启服务：保留现有业务提示；忙碌/进度若有，统一遮挡规格；无则不加。
- 剪贴板导入导出结果 Snackbar 默认。

### 6.11 帮助页与外部资源页

**帮助（`HelpScreen.kt`）**

- 链接行 ripple 保持；静态内容不做入场错峰；系统转场进入/退出。

**外部资源（`ProvidersScreen.kt`）**

- 单条更新：更新图标 ↔ `CircularProgressIndicator` `Crossfade 120ms`；更新时间文本每分钟刷新不加动画。
- `content → empty/loading`：160ms 交叉淡出；失败 Snackbar 默认。
- “更新全部”顶栏按钮加载态统一；更新过程中行状态色过渡 150ms。

### 6.12 新建配置、配置属性、异常页

- 新建配置页（`NewProfileScreen.kt`）：
  - `CreatingOverlay` 统一为 `NetClashBusyOverlay`，遮罩与卡片 160–180ms 淡入，退出 140ms。
  - 内置方式行、外部应用行 ripple；外部应用行长按保留。
- 配置属性页（`PropertiesScreen.kt`）：
  - 保存 `ProcessingOverlay` 统一忙碌遮罩规格；文案变化 `Crossfade 120ms`。
  - 各属性输入弹窗统一 Dialog 动效；校验错误文案动画。
  - “退出而不保存”确认弹窗统一。
- 应用损坏 / 崩溃页（`ApkBrokenScreen` / `AppCrashedScreen`）：
  - 崩溃日志加载态 → 内容 `160ms` 交叉淡出；其余静态。
- 通用：所有 `CircularProgressIndicator` 仅保留自身旋转；不做缩放弹入。

### 6.13 Activity 级转场（明确不改）

- 子页 Activity（Properties、Files、NewProfile、AccessControl、Logcat、Logs、Help、Providers、AppSettings、异常页）继续使用系统默认窗口转场。
- 原因：此前尝试自绘转场在投影验收环境产生误判，真机正常，相关改动已全部回退（见 `ui-migration-progress.md` §3.3）；子页数量多、统一改造收益低风险高。
- 唯一检查项：确保各子页 `enableEdgeToEdge` 与 `NetClashTheme` 根背景为语义 `surfaceCanvas`，避免系统转场瞬间出现白底闪屏；如实测存在白闪，再单独评估 `windowBackground` 对齐。

---

## 7. 性能与质量约束

1. **优先 draw 阶段**：指示器、按压、渐隐使用 `drawBehind` / `graphicsLayer { ... }` lambda，避免每帧重组；颜色状态使用 `animateColorAsState`。
2. **禁止逐项动画的高频场景**：实时日志新消息、流量数值、延迟测试批量刷新、搜索逐字过滤、每分钟时间文案刷新、配置外部更新轮询。
3. **列表动画节制**：仅通过 `Modifier.animateItem`；初始加载不播放；筛选/排序只保留 `placementSpec`；不可对每个 item 手写 `AnimatedVisibility`。
4. **布局动画上限**：仅允许单行/单字段的展开收起（搜索栏、错误文案、操作胶囊）；不得对大卡片、列表或整页做高度/尺寸动画。
5. **页面切换成本**：`AnimatedContent` 期间最多两份页面组合同时存在 ≤240ms；不在过渡中触发新的数据加载；若掉帧，按 §10 回退纯淡入。
6. **弹窗退出生命周期**：由 Host 持有可见状态，退场完成后再释放内容；不得内存泄漏或拦截后续输入。
7. **主题快照**：单张降采样位图，过渡结束或再次切换时立即释放；避免连续快速切换叠加多张。
8. **无限动画**：仅进度指示器；页面离开组合自动取消；禁止自写 `while (true) { animateTo }`。
9. **可打断**：弹簧目标值更新自然重定向；动画期间点击目标控件仍立即响应。
10. **触感**：仅状态切换/确认时触发；不与滚动、长按、拖动叠加高频震动。

---

## 8. 实施阶段与验收

原则：延续协作约定，**每次只推进一个阶段并停下给用户验收**，通过后再进入下一阶段；不擅自提交或推送，是否提交由用户指令决定。

### 阶段 0：动效基建（无视觉变化）

- 扩展 `ui/theme/Motion.kt`（时长、缓动、`LocalReducedMotion`、tween 助手）。
- 新增 `ui/components/motion/` 共享封装（按压、滑动指示器、内容切换、展开、列表、弹窗 Host、忙碌遮罩）。
- 显式添加 `androidx.compose.animation` 依赖。
- 验收：`:app:compileAlphaDebugKotlin` 通过；无页面视觉/行为变化。

### 阶段 1：通用控件（P0）

- `NetClashSwitch` 规格修正与按压反馈。
- 顶栏返回/操作按压、ripple 边界、加载态 Crossfade、操作胶囊显隐、标题 Crossfade。
- `NetClashDialog` 迁移到 `NetClashDialogHost`（含完整退场）；抽取 `NetClashBusyDialog`；各页面弹窗统一。
- `NetClashTextField` 聚焦/错误动效；`DropdownMenu` 箭头旋转与勾选过渡。
- `LinearProgressIndicator` 出现方式统一为顶部覆盖/淡入。
- 验收：抽测弹窗进出场、开关、TopBar 加载、返回按钮、文本框错误提示。

### 阶段 2：导航壳与页面切换（P0）

- `SaveableStateHolder` 保留 Tab 状态。
- `NetClashContentSwap` 接入 Tab 切换（方向 + 淡入位移）。
- 底部导航：修复按压目标、图标 Crossfade、颜色/规格统一；Rail 确认无叠加动画。
- 首页回顶曲线/时长统一；回顶逻辑可推广到代理/配置列表（视用户确认）。
- 验收：四 Tab 来回切换、再次点击回顶、宽屏 Rail 切换、RTL 方向、连续快速点击不卡顿。

### 阶段 3：首页与代理页（P1）

- 首页状态颜色/按钮文案/忙碌态动效。
- 代理页：模式选择滑动指示器、分组箭头旋转、列表/网格交叉淡出、节点选中与勾选、排序 `animateItem`、边缘渐隐淡入淡出、加载态淡入、测试延迟按钮过渡。
- 验收：浅/深色下代理模式切换、节点选择、视图切换、排序、测试延迟、滚动边缘渐隐。

### 阶段 4：列表与数据页（P1）

- 配置页：列表项动画、当前标识动效、统一忙碌对话框。
- 日志列表/详情/实时流：状态交叉淡出、遮罩动效、回到底部胶囊（可选 P2，单独确认）。
- 文件管理：目录前进/后退过渡、标题 Crossfade、忙碌条覆盖、列表项动画、弹窗错误动画。
- 分应用代理：搜索栏展开/收起、图标淡入、选择/排序动效。
- 外部资源：更新按钮过渡、状态切换。
- 验收：逐页实测增删/排序/目录切换/搜索/实时日志追尾不抖动。

### 阶段 5：表单、设置与主题（P1/P2）

- 主题切换快照淡出（含系统跟随场景）；失败时安全回退即时切换。
- 新建配置、配置属性忙碌遮罩统一；应用设置/设置子页禁用态与弹窗统一；异常页加载过渡。
- 验收：主题深/浅反复切换无白闪、无滚动丢失；浮层与弹窗组合时序自然。

### 阶段 6：全盘验收与收尾（P1）

- 减少动效模式全量走查（`animator_duration_scale = 0`）。
- RTL、大字体、TalkBack、深色模式、宽屏专项中与动效相关部分。
- 性能采样（`gfxinfo`）与低端/高端刷新率观察；若有卡顿按预案回退。
- 更新本方案“实施状态”与 `ui-migration-progress.md`；清理所有临时测试产物。

---

## 9. 验收清单与测试方法

### 9.1 动效验收清单

- [ ] 所有可点击行/按钮按压有即时反馈；悬浮圆按钮/胶囊有 0.94–0.96 按压缩放；ripple 不超出按钮本体。
- [ ] 所有入场动画 ≤250ms；退场短于入场；无无限装饰动画。
- [ ] 底部导航指示器跟手滑动、宽度自适应、颜色同步；按未选中 Tab 不缩放选中胶囊。
- [ ] Tab 切换有方向位移与淡入，快速连续切换不闪烁；各 Tab 滚动位置保留；再次点击当前 Tab 平滑回顶。
- [ ] Switch 轨道色与滑块 160–200ms，滑块使用空间弹簧；整行可点。
- [ ] 模式选择器胶囊滑动；节点选中态背景/文字/勾选过渡；列表/网格切换交叉淡出；排序重排平滑。
- [ ] 边缘渐隐平滑淡入淡出，无突然出现/消失。
- [ ] 所有弹窗有完整入场与退场（不会瞬间消失）；忙碌遮罩与对话框风格一致；进度文案切换不跳变。
- [ ] 列表增删重排平滑；初始加载不播放整屏动画；搜索过滤、日志追加、流量数字无逐项动画。
- [ ] 文件目录前进/后退方向一致，标题同步过渡，忙碌条不推挤内容。
- [ ] 分应用代理搜索栏展开/收起平滑；应用图标占位→图标淡入。
- [ ] 主题切换色过渡自然，无白闪、无状态丢失；快速重复切换不叠加残影/不卡死。
- [ ] 系统“移除动画”开启时：无位移/缩放/回弹，仅短淡入或直接切换；无循环动画；进度指示器保留。
- [ ] RTL 下位移方向镜像正确；大字体下无裁剪、重叠或布局跳动。
- [ ] 动画播放中控件可点击；禁用态过渡自然；触感与关键切换同帧。
- [ ] 实测无可见掉帧；无位图/协程泄漏。

### 9.2 测试矩阵

| 维度 | 取值 |
| --- | --- |
| 主题 | 浅色 / 深色 / 跟随系统 |
| 字号 | 默认 / 1.3x / 2.0x（系统字体缩放） |
| 方向 | LTR / RTL |
| 动效设置 | 正常 / `animator_duration_scale=0.5` / `0`（移除动画） |
| 宽度 | Compact `<600dp` / Medium `≥600dp` / Expanded `≥840dp` |
| 页面 | 首页、代理、配置、设置及各子页、弹窗、菜单、实时日志、文件管理、分应用代理 |

### 9.3 设备与命令

参考 `ui-migration-progress.md` §5（设备 `V2408A`，Android 17，`1440×3168 @560dpi`，包名 `com.netscope.clash`）：

```powershell
# 编译
.\gradlew.bat :app:compileAlphaDebugKotlin --console=plain

# 打包
.\gradlew.bat :app:packageAlphaDebug --console=plain

# 安装
adb install -r "D:\Dev\ClashMetaForAndroid\app\build\outputs\apk\alpha\debug\cmfa-2.11.38-alpha-arm64-v8a-debug.apk"

# 启动
adb shell monkey -p com.netscope.clash -c android.intent.category.LAUNCHER 1

# 模拟移除动画（测试完务必恢复为 1）
adb shell settings put global animator_duration_scale 0
adb shell settings put global animator_duration_scale 1

# 帧率采样（先 reset，操作后查看 Janky frames）
adb shell dumpsys gfxinfo com.netscope.clash reset
adb shell dumpsys gfxinfo com.netscope.clash
```

### 9.4 协作与边界

- 实机验收按协作约定在用户授权/明确要求后进行；每阶段完成停下等用户确认。
- 不读取、不记录用户真实配置内容、节点详情或账号信息；验证主题/代理动效时只观察界面状态。
- 临时截图、屏幕录制与 UI dump 只放系统临时目录，结束后删除。
- 不自行安装测试工具；不因验收改动无关模块。

---

## 10. 决策记录与开放问题

| 编号 | 议题 | 当前建议 | 备选/风险 |
| --- | --- | --- | --- |
| D1 | Tab 切换形态 | 方向位移 12dp + 淡入，200ms | 若中端机掉帧或廉价感明显 → 纯淡入 160ms |
| D2 | Tab 状态保留 | 使用 `SaveableStateHolder` 保留各 Tab 滚动位置 | 若产品希望切 Tab 必回顶 → 不保留；当前建议保留 + 再点回顶 |
| D3 | 主题过渡实现 | 根 View 快照淡出 200ms | 若快照实现复杂或耗内存 → 先做直接切换，作为后续优化 |
| D4 | 模式选择指示器规格 | 统一 200ms `Standard` 位移（比非对称弹簧更稳） | 非对称 spatial 更“M3E”，实测对比后二选一 |
| D5 | 实时日志“回到底部”胶囊 | P2 可选增强，需新增字符串 | 不纳入本次也可，仅保留自动跟随逻辑 |
| D6 | 首页按钮“连接中”内联进度 | 建议加入（需新增字符串） | 若不加，至少保留禁用态过渡 |
| D7 | M3 1.5 `MotionScheme` | 保持自管 Token，升级后映射替换 | 不在本方案内升级依赖 |
| D8 | Activity 转场 | 保留系统默认 | 不纳入自绘转场；白闪问题单独观察 |
| D9 | 是否提供应用内“动效强度”设置 | 不提供，只跟随系统动画缩放 | 后续有用户反馈再评估 |

---

## 11. 附录：预估改动文件清单

| 阶段 | 文件 | 改动概览 |
| --- | --- | --- |
| 0 | `ui/theme/Motion.kt` | 新增时长/缓动/`LocalReducedMotion`/tween helpers |
| 0 | `ui/components/motion/*`（新增） | 按压、滑动指示器、内容切换、展开、列表、弹窗 Host、忙碌遮罩 |
| 0 | `gradle/libs.versions.toml`、`app/build.gradle.kts` | 显式 `androidx.compose.animation` |
| 1 | `ui/components/NetClashSwitch.kt` | 滑块 spatial spring、按压/禁用反馈 |
| 1 | `ui/components/NetClashTopBar.kt` | 按压、ripple 边界、加载 Crossfade、胶囊显隐、标题 Crossfade |
| 1 | `ui/components/NetClashDialog.kt`、`ui/components/NetClashBusyDialog.kt`（新增） | Host 进出场、统一忙碌弹窗 |
| 1 | `ui/components/NetClashTextField.kt`、`NetClashDropdownMenu.kt` | 聚焦/错误动效；箭头旋转、勾选过渡 |
| 1 | 各页面弹窗调用点（`profiles/`、`files/`、`properties/`、`settings/`、`logs/`） | 迁移到统一 Dialog Host |
| 1 | `profiles/ProfilesScreen.kt` | 移除私有 `BusyDialog`，改用公共组件 |
| 2 | `ui/NetClashApp.kt` | 状态保存、Tab 切换、底部导航修复与图标过渡 |
| 2 | `ui/home/HomeScreen.kt` | 回顶动画规格 |
| 3 | `ui/home/HomeScreen.kt` | 状态颜色、按钮文案/忙碌态 |
| 3 | `ui/proxy/ProxyScreen.kt` | 指示器、节点选中、视图切换、排序列表、边缘渐隐、加载过渡 |
| 4 | `ui/profiles/ProfilesScreen.kt` | 列表项动画、当前态过渡 |
| 4 | `ui/logs/LogsScreen.kt`、`LogcatScreen.kt` | 状态交叉淡出、遮罩过渡（可选回底胶囊） |
| 4 | `ui/files/FilesScreen.kt` | 目录过渡、标题、忙碌条、列表项、错误动画 |
| 4 | `ui/access/AccessControlScreen.kt` | 搜索栏展开、图标淡入、选择/排序 |
| 4 | `ui/providers/ProvidersScreen.kt` | 更新按钮过渡、状态切换 |
| 5 | `ui/theme/Theme.kt` 或根 Activity | 主题快照过渡接入 |
| 5 | `ui/newprofile/NewProfileScreen.kt`、`ui/properties/PropertiesScreen.kt` | 忙碌遮罩、弹窗统一 |
| 5 | `ui/settings/SettingsScreen.kt`、`SettingRows.kt`、`NetworkSettingsScreen.kt`、`OverrideSettingsScreen.kt`、`MetaFeatureSettingsScreen.kt`、`ui/appsettings/AppSettingsScreen.kt` | Switch/禁用态/弹窗统一 |
| 5 | `ui/crash/AppCrashedScreen.kt` | 加载→内容过渡 |
| 6 | `docs/ui-motion-spec.md`、`docs/ui-migration-progress.md` | 更新实施状态、验收记录 |

---

## 12. 实施状态

> 本文档当前为**方案待评审**；尚未修改任何业务代码。评审通过后从“阶段 0”开始，每阶段完成停下给用户验收。
