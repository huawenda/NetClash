# NetClash

基于 [Clash Meta for Android](https://github.com/MetaCubeX/ClashMetaForAndroid)（mihomo / Clash.Meta 内核）二次开发的 Android 客户端，使用 **Jetpack Compose + Material 3 Expressive** 重做了全部界面与交互。

- 安装包：见 [Releases](../../releases)
- 应用包名：`com.netscope.clash`
- 系统要求：Android 5.0+（推荐 Android 7.0+），支持 `arm64-v8a` / `armeabi-v7a` / `x86_64` / `x86`

## 特性

所有核心功能（代理、规则、订阅配置、TUN、覆写、分应用代理等）继承自 Clash Meta for Android，在此基础上重做了整套 UI：

- **统一 Compose 界面**：首页、代理、配置、设置与其子页、日志、实时日志、文件管理、配置属性、分应用代理、新建配置、帮助、异常页全部迁移到 Compose。
- **首页连接主卡**：连接状态胶囊 + 当前网络类型（Wi-Fi / 移动网络）、当前节点与公网出口 IP（点按打开出口详情抽屉）、流量统计、下拉刷新。
- **延迟检测**：百度 / 腾讯 / GitHub / Google 四目标；连接后自动预热并取稳定第二轮结果，未连接时自动检测仅测百度 / 腾讯。
- **实时连接**：全屏连接列表每秒刷新内核连接快照，按「全部 / 直连 / 代理」分类、按策略组分组展示应用、主机、协议、最终出口节点、上 / 下行流量与连接时长；支持搜索。
- **代理页**：模式分段选择、策略组下拉菜单、标准行与紧凑网格视图切换、列表动效。
- **配置页**：当前配置渐变主卡，切换配置带淡入 / 上移动效与触感反馈；支持订阅更新、URL 与文件导入、新建配置。
- **弹窗体系统一**：大圆角卡片材质（高光描边 + 多层真实投影）、填充式输入槽、圆角选项行、确认 / 忙碌 / 破坏性弹窗。
- **动效与适配**：统一时长 / 缓动 Token，支持系统「减少动画」降级；深色模式、状态栏 / 导航栏图标跟随主题，自适应底部导航与宽屏布局。

## 安装

1. 打开 [Releases](../../releases) 下载最新版本 APK：
   - `arm64-v8a`：绝大多数现代手机（推荐）
   - `armeabi-v7a`：较旧的 32 位设备
   - `x86_64` / `x86`：模拟器
   - `universal`：不确定架构时使用（体积较大）
2. 安装后按提示授予 VPN 权限并选择配置文件。

> 说明：当前 Release 若未注入正式签名密钥，会回退为 Android 调试签名，仅用于个人测试与体验；如需长期升级安装，请按下文配置 `signing.properties` 后自行构建签名版本。

## 构建

1. 拉取仓库及子模块

   ```bash
   git submodule update --init --recursive
   ```

2. 准备 **OpenJDK 21**、**Android SDK**、**CMake**、**Go**（版本见 `.github/workflows/build-debug.yaml`）

3. 在项目根目录创建 `local.properties`

   ```properties
   sdk.dir=/path/to/android-sdk
   # 当前应用包名与命名（可选）
   custom.application.id=com.netscope.clash
   remove.suffix=true
   ```

4. （可选）在项目根目录创建 `signing.properties` 使用自有签名（`release.keystore` 放在项目根目录）

   ```properties
   keystore.password=<key store password>
   key.alias=<key alias>
   key.password=<key password>
   ```

5. 构建

   ```bash
   # Debug 版本
   ./gradlew :app:assembleAlphaDebug

   # Release 版本（R8 压缩、按 ABI 分包 + universal）
   ./gradlew :app:assembleAlphaRelease
   ```

   产物位于 `app/build/outputs/apk/alpha/{debug,release}/`。

## 已知限制

- **实时连接**数据来自 Clash 内核的 TUN 连接快照：仅连接开启时可用，未连接时显示占位提示；不进入 Clash 的连接（私有地址绕过、分应用排除等）不会出现在列表中。
- 普通权限下无法枚举未连接时的系统级 socket 连接。
- 实时连接中的「直连」表示连接命中 `DIRECT` 或直连类策略组（仍经过 Clash 规则匹配），不是「没走 Clash」。

## 相关文档

- UI 设计规范：[`docs/ui-design-spec.md`](docs/ui-design-spec.md)
- 动效方案：[`docs/ui-motion-spec.md`](docs/ui-motion-spec.md)
- UI 迁移进度：[`docs/ui-migration-progress.md`](docs/ui-migration-progress.md)

## 致谢与许可

- 内核与原始 Android 客户端：[MetaCubeX/ClashMetaForAndroid](https://github.com/MetaCubeX/ClashMetaForAndroid)、[MetaCubeX/Clash.Meta](https://github.com/MetaCubeX/Clash.Meta)（mihomo）
- 遵循 GPL-3.0 许可，详见 [`LICENSE`](LICENSE) 与 [`NOTICE`](NOTICE)。本项目与上游及 Telegram 均无从属关系。
