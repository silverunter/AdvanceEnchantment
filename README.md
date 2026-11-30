# SilverEnchantments

配置驱动的 Minecraft 自定义附魔插件 · Paper 1.21.4 · Java 21

每个附魔一个 YAML 文件，附魔行为由「触发器 + 效果 + 条件」三段式声明，数值全部支持表达式，改配置即可热重载，不需要碰代码。

```yaml
# enchants/lightning.yml 片段
placeholder:
  chance: "10 * %level%"
  damage: "1 + 0.5 * %level%"

effects:
  - id: lightning
    triggers: [melee_attack]
    damage: "%damage%"
    effect-only: true
    conditions:
      - id: chance
        chance: "%chance% / 100"
```

## 环境要求

| 项 | 版本 |
|---|---|
| 服务端 | Paper 1.21.4（api-version 1.21） |
| Java | 21 及以上 |
| 构建 | Maven 3.9+ |

## 构建与安装

```bash
cd SilverEnchantments
mvn clean package
# 产物：target/SilverEnchantments-2.0.0.jar
```

把 jar 丢进 `plugins/` 重启即可。首次启动会生成 `config.yml`、`messages.yml`、`rarities.yml` 与 `enchants/` 下的 9 个示例附魔。

> 注意：`pom.xml` 中资源的 filtering 必须保持关闭，否则 `%level%` 这类占位符会被 Maven 在打包阶段替换掉。

## 目录结构

```
src/main/java/com/silverenchant/
├── SilverEnchantments.java   插件主类，装配与重载
├── enchant/                  附魔定义、加载、PDC 读写、附魔/移除服务
├── expression/               表达式编译、求值与缓存
├── effect/                   触发器上下文、效果参数解析、效果注册表
├── condition/                条件注册表
├── listener/                 事件入口（触发分发、拖放、Lore 刷新）
├── acquisition/              附魔台 / 村民 / 战利品 / 铁砧
├── gui/                      附魔百科、详情页、装备总览
├── command/                  命令与 Tab 补全
├── config/                   config.yml 与 text 文案封装
├── text/                     MiniMessage 渲染与 & 颜色码转换
├── util/                     罗马数字、物品判断等小工具
└── api/                      对外 API 与可取消事件
```

## 附魔文件字段

| 字段 | 说明 |
|---|---|
| `id` | 唯一 ID，同时是 PDC 键 `se_<id>` |
| `aliases` | 旧 ID 别名，读写时自动归一 |
| `display-name` | 支持 MiniMessage 与 `&` 颜色码 |
| `description` | 列表，逐行显示在 Lore 中，可用占位符 |
| `max-level` | 等级上限 |
| `rarity` | 对应 `rarities.yml` 中的键 |
| `type` | `normal` / `curse` 等分类，用于 GUI 分组 |
| `targets` | 可附着的物品，支持材料名、Tag、`SWORD`/`WEAPON`/`ARMOR`/`TOOL`/`RANGED`/`ALL` |
| `placeholder` | 自定义变量，值本身可以引用其他变量 |
| `acquisition` | 四条获取途径的开关、权重、等级区间与价格 |
| `effects` | 效果列表，每个效果可带 `triggers` 与 `conditions` |
| `conflicts` | 与其他附魔 ID 互斥 |

### 表达式与占位符

内置运算符 `+ - * / % ^`、括号，函数 `min` `max` `abs` `floor` `ceil` `round` `sqrt` `pow` `clamp` `random`，以及 `%level%`、`%max_level%`、`%random%` 与自定义变量。

变量之间可以互相引用（如 `damage` 用到 `chance`），求值是惰性的，并带环检测，不会因为循环引用变成 0 或爆栈。编译结果带缓存，重载时会失效。

### 触发器

`melee_attack` · `projectile_hit` · `take_damage` · `kill_entity` · `block_break` · `item_damage`

### 效果（16 种）

`damage_multiplier` `damage_add` `damage_reduction` `absorb` `potion_effect` `ignite` `lightning` `explosion` `life_steal` `heal` `xp` `drop_multiplier` `knockback` `durability` `sound` `particle`

### 条件（14 种）

`chance` `permission` `world` `time` `weather` `sneaking` `sprinting` `health` `food` `target-type` `has-potion-effect` `on-fire` `y-level` `block-type`

所有条件都支持 `invert: true` 取反。

## 获取途径

| 途径 | 配置节 | 行为 |
|---|---|---|
| 附魔台 | `enchanting-table` | 按 `base-chance / chance-reduction^n` 递减，等级受 `level-curve` 影响；书只有 `supports-book` 的附魔能出 |
| 村民 | `villager` | 劫持图书管理员交易，按 `pass-through-chance` 保留部分原版交易 |
| 战利品 | `loot` | 箱子、钓鱼、生物掉落、袭击，可用 `filters` 限定战利品表 |
| 铁砧 | `anvil` | 附魔书合并：同级 +1，高级覆盖低级，受 `max-level` 限制 |

另有拖放附魔：手持附魔书右键背包物品，按 `drag-and-drop.cost-levels` 扣经验，默认关闭。

## 命令与权限

| 命令 | 权限 | 说明 |
|---|---|---|
| `/se book` | `silverenchant.use` | 打开附魔百科（也可用 `/enchantbook`） |
| `/se equipment` | `silverenchant.use` | 查看装备附魔总览 |
| `/se list [页码]` | `silverenchant.use` | 列出全部附魔 |
| `/se info <id>` | `silverenchant.use` | 查看附魔详情 |
| `/se apply <id> [等级]` | `silverenchant.admin` | 给主手物品附加 |
| `/se remove <id\|all>` | `silverenchant.admin` | 移除附魔 |
| `/se give <玩家> <id> [等级] [数量]` | `silverenchant.admin` | 发放附魔书 |
| `/se reload` | `silverenchant.admin` | 热重载配置 |
| `/enchanthelp` | `silverenchant.use` | 帮助 |

## 从 v1 迁移

1. **附魔数值**：v1 的 `enchants.yml` 已废弃，v2 只读 `enchants/` 目录（支持任意层级子目录）。把旧数值搬进对应附魔文件即可，`/se reload` 生效。
2. **玩家物品不用迁移**：PDC 键仍是 `se_<id>`，旧存档物品可直接读取；旧 ID `lighting` 通过 `lightning.yml` 中的 `aliases` 兼容，读写时自动归一为新 ID。
3. **命令与权限不变**，仅移除了 `enchantbook` 的 `ec` 别名，避免与其他插件冲突。

## 开发者 API

```java
// 附加附魔，返回 EnchantService.Result（SUCCESS / CONFLICT / NOT_APPLICABLE …）
EnchantService.Result r = SilverEnchantsAPI.apply(item, "lightning", 3, player, false);

int level = SilverEnchantsAPI.getLevel(item, "lightning");   // 0 表示没有该附魔
ItemStack book = SilverEnchantsAPI.createBook("lightning", 3);
boolean has = SilverEnchantsAPI.isCustomEnchant("lightning");
```

`CustomEnchantApplyEvent` 与 `EnchantTriggerEvent` 均可取消；后者在效果执行前触发，可用于按世界/区域屏蔽附魔。
