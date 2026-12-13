# Auto Clicker 模组

一个用于 **Minecraft Java 1.21.11 + NeoForge 21.11.x** 的客户端连点器模组，带图形配置界面、CPS 范围随机化和丰富的**条件过滤系统**。

> ⚠️ 本模组为客户端辅助工具，请仅在**单人游戏**或**明确允许此类模组的服务器**使用。作者不支持在禁止连点器的公共服务器上使用。

## 纯客户端说明（重要）

本模组是**纯客户端模组**：服务端无需安装，也不会注册任何自定义网络通道或数据包。

| 项目 | 情况 |
|------|------|
| 侧别声明 | `@Mod(dist = Dist.CLIENT)`，依赖声明 `side="CLIENT"` |
| 服务端安装 | 不需要，服务端未安装也能正常进服 |
| 自定义网络包 | 无，代码中没有 channel / payload 注册 |
| 点击方式 | 通过原版攻击 / 使用动作发出，协议层与真实点击一致 |
| 可读取内容 | 仅客户端本地配置与玩家状态 |

但请注意：**本模组不是“服务器检测不到”的隐身工具**，也没有任何反检测或伪装设计。

- 原版 / Paper 服务端无法读取客户端 `mods` 文件夹，也收不到本模组的模组列表。
- 服务端可能通过 `minecraft:brand` 看到客户端为 NeoForge，但无法据此得知安装了哪些模组。
- 服务端反作弊可以根据点击间隔、CPS 稳定性、连续挂机时长、命中率、视角变化等**行为特征**进行判断；随机 CPS 只能让节奏不那么机械，不等于隐身。
- 管理员可以通过录屏、截图等方式直接看到界面。
- 是否允许使用取决于服务器规则；因使用本模组导致的封禁或处罚，作者不承担责任。

**建议**：仅在单人游戏或明确允许连点器的服务器使用。

## 功能

### 核心

- **左键（攻击）/ 右键（使用）独立连点**，可分别开关
- **CPS 范围随机化**：每次点击在 `[最小 CPS, 最大 CPS]` 区间内随机取值，更接近真实操作
- **右键真实 CPS**：直接调用原版 `startUseItem()`，绕过原版按住右键的 4 tick（约 5 CPS）冷却，设置多少就点多少
- **图形配置界面**：三个标签页，按 `O` 打开，所有设置实时保存
- **HUD 状态显示**：屏幕角落显示运行状态，可切换四个位置

> CPS 上限为 **20**（受客户端 20 tick/秒限制），设置更高会按 20 执行。

### 点击条件（可自定义）

| 条件 | 适用键 | 说明 |
|------|--------|------|
| 遵守攻击冷却 | 左键 | 只在武器冷却完成后攻击，适合 AFK 农场 |
| 仅瞄准生物 | 左键 | 只看向生物时才点击，避免误点方块 |
| 仅敌对生物 | 左键 | 只攻击怪物，不误伤动物/村民 |
| 仅瞄准方块 | 右键 | 只在看向方块时使用，适合自动放置 |
| **仅手持方块** | 左右键 | 主手持方块时才连点 |
| **仅手持工具** | 左右键 | 主手持镐/斧/铲/锄时才连点 |
| **仅手持剑** | 左右键 | 主手持剑时才连点 |
| **仅手持食物** | 左右键 | 主手持可食用物品时才连点 |
| **仅空手** | 左右键 | 主手为空时才连点 |

> 手持条件可以叠加（同时满足才生效）。例如「仅手持方块 + 仅瞄准方块」= 只在拿方块对着方块时触发放置。

### 全局暂停条件

| 条件 | 说明 |
|------|------|
| 潜行时暂停 | 按住 Shift 时暂停所有连点，防止误操作 |
| 打开界面时暂停 | 打开箱子、聊天框等界面时暂停 |
| 旁观模式暂停 | 旁观模式下不连点 |
| 死亡时自动关闭 | 玩家死亡时自动关闭连点器 |

## 按键

| 按键 | 功能 |
|------|------|
| `O` | 打开 / 关闭配置界面 |
| `I` | 一键开启 / 关闭连点器 |

按键可在 Minecraft 的"控制设置"中修改（分类：**Auto Clicker**）。

## 语言 / Language

界面文本**跟随游戏语言自动切换**，无需手动设置：

| 游戏语言 | 界面 |
|----------|------|
| 简体中文（`zh_cn`） | 简体中文 |
| 繁體中文（`zh_tw` / `zh_hk`） | 繁體中文 |
| 其他任何语言 | English（默认回退） |

- 所有 GUI 文案、按钮、tooltip、HUD 状态、聊天提示、按键分类名都通过语言文件 `assets/autoclicker/lang/*.json` 提供，代码中没有硬编码文本。
- 新增语言：复制 `en_us.json` 改名为对应语言代码（如 `ja_jp.json`、`de_de.json`），翻译值即可，无需改 Java 代码。未提供的语言会自动回退到英文。

## 小白安装（不想编译）

1. 安装 **Minecraft Java 版 1.21.11**。
2. 安装匹配版本的 **NeoForge 21.11.x**（建议 21.11.45 或更高）。
3. 前往 [Releases](https://github.com/ChenjunMC/autoclicker-neoforge/releases) 下载 `autoclicker-1.0.4.jar`。
4. 把 JAR 放进游戏目录的 `mods/` 文件夹。
5. 启动游戏，按 `O` 打开设置，按 `I` 开关连点器。

> 只需要 JAR 就能运行，不需要安装源码。此项目同时适合作为 NeoForge 客户端模组入门模板。

## 作为模板二次开发

推荐先修改以下位置：

| 想改什么 | 修改文件 |
|----------|----------|
| 模组名称、版本、作者、描述 | `gradle.properties` |
| 模组 ID、包名 | `gradle.properties` 与 Java 包目录 |
| 默认按键、连点速度 | `core/ClickerCore.java` |
| 默认配置值 | `config/ClickerConfig.java` |
| 配置界面 | `client/gui/ConfigScreen.java` |
| 中文 / 英文 / 繁体中文文本 | `resources/assets/autoclicker/lang/` |

## 构建

需要 **JDK 21**（1.21.11 使用 Java 21 工具链）。

```bash
# Windows
gradlew.bat build

# macOS / Linux
./gradlew build
```

构建产物在 `build/libs/autoclicker-1.0.4.jar`，把它放进游戏目录的 `mods/` 文件夹即可。

开发运行：

```bash
./gradlew runClient
```

## 配置文件

首次运行后会在 `config/autoclicker.json` 生成配置文件，可直接编辑（游戏内 GUI 的修改会自动保存到此文件）。例如：

```json
{
  "left": {
    "active": true,
    "minCps": 8,
    "maxCps": 14,
    "mobMode": false,
    "hostileOnly": false,
    "respectCooldown": true,
    "whenHolding": { "holdBlock": false, "holdTool": false, "holdSword": false, "holdFood": false, "holdNothing": false }
  },
  "right": { "active": true, "minCps": 6, "maxCps": 10, "blockOnly": false, "whenHolding": { ... } },
  "global": { "pauseOnSneak": false, "pauseWhenUiOpen": false, "pauseWhenSpectator": true, "disableOnDeath": true },
  "hud": { "enabled": true, "location": "top-left" }
}
```

## 项目结构

```
src/main/java/com/example/autoclicker/
├── AutoClickerMod.java          # 主类，事件注册入口
├── config/ClickerConfig.java    # 配置数据结构（含手持条件）
├── core/ClickerCore.java        # 连点逻辑、CPS 随机化、条件判断、按键、配置持久化
└── client/
    ├── ClientSetup.java         # 按键注册、tick、HUD 渲染
    └── gui/ConfigScreen.java    # 三标签页图形配置界面
src/main/resources/assets/autoclicker/lang/
├── en_us.json                   # 英文（默认回退）
├── zh_cn.json                   # 简体中文
├── zh_tw.json                   # 繁体中文（台湾）
└── zh_hk.json                   # 繁体中文（香港）
```

## API 版本说明

1.21.11 与新版本（如 26.x）的 API 差异较大，本项目使用以下 1.21.11 专有 API（已对照同版本 `v21.11.0` 开源实现核实）：

- `net.minecraft.resources.Identifier`
- `org.lwjgl.glfw.GLFW.GLFW_KEY_*` 键码
- `GuiGraphics` + `drawString`（HUD 与 GUI 渲染，非新版的 `GuiGraphicsExtractor`）
- `KeyMapping.Category.register(...)` + `KeyMapping#setDown(boolean)`
- `player.swing(InteractionHand.MAIN_HAND)` 单参数重载
- `player.displayClientMessage(text, true)` 消息提示
- `RenderGuiEvent.Pre` / `ClientTickEvent.Post` / `RegisterKeyMappingsEvent`
- `ItemStack.is(TagKey)` / `ItemTags.SWORDS|PICKAXES|...` / `ItemStack.has(DataComponents.FOOD)` 手持物品判断

## 更新日志

### v1.0.4（当前）

- **修复右键 CPS 形同摆设**：原版 `startUseItem()` 有 `rightClickDelay = 4 tick` 的硬性冷却，之前只把按键模拟为「按住」，右键实际被锁在约 5 CPS，和原版完全一样。现在每次点击直接调用原版 `startUseItem()`，绕过该冷却。
- **修复 CPS 整数取整偏低**：间隔原本用 `round(20 / cps)` 并额外多等 1 tick，导致 15 CPS 实际只有 10 CPS。改为浮点累加，长期平均精确等于设置值。
- 已实机验证：设置 15 CPS，日志计数稳定 15 次/秒（修复前 5~10），生存模式连续放置方块正常消耗。
- 说明：客户端只有 20 tick/秒，CPS 上限为 20，设置更高按 20 执行。

### v1.0.3

- **完整的语言自适应**：所有界面文本改为语言文件驱动，跟随游戏语言自动切换；默认英文，简体中文 / 繁体中文（台湾、香港）自动匹配，其他语言回退英文。
- 新增 **繁体中文** 语言文件（`zh_tw.json`、`zh_hk.json`）。
- 修复 HUD 位置按钮显示内部值（`top-left`）的问题，现在显示当前语言的「左上角 / Top Left」等名称。
- 修正简体中文语言文件中的一处文案笔误。
- 已实机验证：`zh_cn`、`zh_tw`、`zh_hk`、`en_us` 四种语言下的 GUI、tooltip、HUD、按键绑定分类显示均正常。

### v1.0.2

- **修复致命崩溃**：`RegisterKeyMappingsEvent` 属于 `IModBusEvent`，之前误挂到游戏事件总线导致模组构造失败、进游戏即崩溃。现仅注册到 mod bus。
- **修复 GUI 小窗口裁剪**：配置界面改为按 GUI 逻辑高度自适应布局，顶部标签、CPS 输入框、两列开关和底部 Done 按钮在任何缩放下都完整可见。
- **修复全局页重叠**：CPS 标签只在左键/右键页显示。
- 按键关闭界面改为 `KeyMapping.matches`，玩家改键后依然生效。
- 已实机验证：客户端启动、进世界、GUI 三页切换、HUD、I 键开关、实际连点挖掘、死亡自动关闭、按键改键均正常。

### v1.0.1

- 首次发布可安装 JAR。
- ⚠️ 该版本存在启动崩溃问题，请勿使用，改用 v1.0.4。

## 许可

MIT
