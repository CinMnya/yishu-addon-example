# 易枢示例附属模组（Yishu Addon Example）

这是**易枢（Yishu）**的一个最小可运行附属模组，用来演示如何基于易枢的公共 API
（`com.chenchen.yishu.api`）扩展内容，而不改动易枢本体一行源码。

> 易枢本体仓库：<https://github.com/CinMnya/mcyishu>

它做了五件事：

1. 注册一门新术数门派 **「掷筊问卦」**（key：`jiao`）→ 可被 `/yishu oracle jiao` 识别；
2. 注册一枚新神煞 **「红鸾星」**（key：`hongluan`）→ 自动进入命盘生成与命盘界面；
3. 挂接一个事件钩子 `SHENSHA_CONTRIBUTE` → 命中神煞 ≥5 枚时掉落额外 +5%；
4. 注册一个自定义方块 **「聚灵玉」**（`spirit_jade`）→ 会发光的装饰方块，走原版 BLOCK/ITEM 注册；
5. 注册一个自定义物品 **「占卜铜钱」**（`divination_coin`）→ 无方块形式的纯物品。

前两项演示「易枢自定义注册表」扩展点（门派/神煞），后两项演示「原版注册表」扩展
（方块/物品 + 创造物品栏）——这是附属 mod 两种最常见的扩展方式。

---

## 一、目录结构

```
yishu-addon-example/
├── build.gradle                  # 依赖易枢本体 + fabric-api + fabric-loader
├── settings.gradle
├── gradle.properties             # 版本号必须与易枢本体一致
└── src/main/
    ├── java/com/example/yishuaddon/
    │   ├── YishuAddonExample.java          # 主入口（注册内容 + 挂事件）
    │   └── content/
    │       ├── ExampleSchool.java          # 自定义门派：实现 DivinationSchool
    │       ├── ExampleShenSha.java         # 自定义神煞：实现 ShenShaMark
    │       └── ExampleBlocks.java          # 自定义方块/物品 + 创造物品栏
    └── resources/
        ├── fabric.mod.json                 # 声明 depends 依赖 yishu
        └── assets/yishuaddon/              # 模型/贴图/语言/方块状态（完整三件套）
```

---

## 二、前置条件

1. **先发布易枢到本地 Maven**（在易枢工程根目录执行）：

   ```bash
   gradle publishToMavenLocal
   ```

   这会把 `com.chenchen.yishu:yishu:1.1.0-beta.1+26.2` 装进 `~/.m2/repository`。

2. **版本号对齐**：本工程的 `gradle.properties` 里 `minecraft_version / loader_version /
   fabric_version / loom_version` 必须与易枢本体完全一致（MC 26.2 未混淆线 + Java 25），
   否则符号对不上或 class 版本不匹配。

---

## 三、构建

```bash
gradle build
```

产物在 `build/libs/yishu-addon-example-1.0.0+26.2.jar`。

把易枢本体的 jar 和这个 jar 一起放进 mods 目录即可。

---

## 四、验证

进游戏后：

- 输入 `/yishu oracle jiao` → 应看到「掷筊问卦」的解读面板（同种子同刻结果可复现）；
- 打开命盘界面（B 键）→ 神煞栏里应出现「红鸾星」；
- 若命中神煞 ≥5 枚，掉落会因事件钩子额外 +5%；
- 创造模式物品栏里应出现「易枢示例」标签，含「聚灵玉」「占卜铜钱」两件物品；
- 放置「聚灵玉」→ 会发光（亮度 15）。

---

## 五、怎么改成你自己的附属模组

1. 改 `gradle.properties` 里的 `mod_id / mod_version / maven_group / archives_base_name`；
2. 改 `fabric.mod.json` 里的 `id / name / description / authors`；
3. 复制 `content/` 下的类为模板，实现你自己的 `DivinationSchool` / `ShenShaMark`，
   或参照 `ExampleBlocks` 注册自己的方块 / 物品；
4. 在 `YishuAddonExample` 里注册它们（`Registry.register(YishuRegistries.SCHOOL, ...)` 或
   `Registry.register(BuiltInRegistries.BLOCK, ...)`）。

更完整的扩展点说明（八张注册表、四个事件钩子、资源包/数据包扩展）见易枢本体的
`docs/ADDON.md`：<https://github.com/CinMnya/mcyishu/blob/main/docs/ADDON.md>

---

## 六、关键约定（26.2 特有，照抄 1.21.x 会崩）

- **没有** `Identifier.of(...)`，用 `Identifier.fromNamespaceAndPath(ns, path)`；
- 依赖配置用普通 `implementation`，不是 `modImplementation`；
- 无 mappings / 无 `remapJar`，产物就是 `jar`；
- 注册用原版 `Registry.register(registry, id, value)`；
- 方块/物品的 `Properties` 必须 `.setId(ResourceKey)`，否则启动即崩；
- 方块资源四件套缺一不可：`blockstates` + `models/block` + `models/item` + `items/<id>.json`（1.21.4+ 物品模型映射）+ 贴图 + `lang`。
