package com.example.yishuaddon;

import com.chenchen.yishu.api.ShenShaAccumulator;
import com.chenchen.yishu.api.ShenShaMark;
import com.chenchen.yishu.api.YishuEvents;
import com.chenchen.yishu.api.YishuRegistries;
import com.example.yishuaddon.content.ExampleBlocks;
import com.example.yishuaddon.content.ExampleSchool;
import com.example.yishuaddon.content.ExampleShenSha;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * 易枢示例附属模组 —— 主入口。
 *
 * <p>演示基于易枢公共 API（{@code com.chenchen.yishu.api}）的三件事：
 * <ol>
 *   <li>往 {@link YishuRegistries#SCHOOL} 注册一门新术数（掷筊问卦）；</li>
 *   <li>往 {@link YishuRegistries#SHENSHA} 注册一枚新神煞（红鸾星）；</li>
 *   <li>挂接 {@link YishuEvents} 事件钩子，在神煞效果累加后再补一笔。</li>
 * </ol>
 *
 * <p>关键约定（务必照做）：
 * <ul>
 *   <li>26.2 无 {@code Identifier.of(...)}，用
 *       {@link Identifier#fromNamespaceAndPath(String, String)}；</li>
 *   <li>注册用原版 {@link Registry#register(Registry, Identifier, Object)}；</li>
 *   <li>入口顺序：先注册内容，再挂事件，顺序无所谓，但都要在 {@link #onInitialize} 里完成。</li>
 * </ul>
 */
public final class YishuAddonExample implements ModInitializer {

    public static final String MOD_ID = "yishuaddon";
    public static final Logger LOGGER = LoggerFactory.getLogger("YishuAddonExample");

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        LOGGER.info("[YishuAddonExample] 示例附属模组加载中……");

        // ---- 1. 注册自定义门派 ----
        Registry.register(YishuRegistries.SCHOOL, id("jiao"), ExampleSchool.INSTANCE);

        // ---- 2. 注册自定义神煞 ----
        Registry.register(YishuRegistries.SHENSHA, id("hongluan"), ExampleShenSha.INSTANCE);

        // ---- 3. 注册自定义方块 + 物品（原版注册表 + 创造物品栏）----
        ExampleBlocks.init();

        // ---- 4. 挂接事件钩子：神煞效果累加完后再补一笔 ----
        //    语义：命中神煞数量越多，掉落越丰（跨神煞组合效果）
        YishuEvents.SHENSHA_CONTRIBUTE.register(YishuAddonExample::onShenShaContribute);

        LOGGER.info("[YishuAddonExample] 完成：已注册门派「{}」、神煞「{}」及 1 个事件钩子。",
                ExampleSchool.INSTANCE.key(), ExampleShenSha.INSTANCE.key());
    }

    /** 神煞效果累加钩子：命中 ≥5 枚神煞时，掉落额外 +5%。 */
    private static void onShenShaContribute(List<ShenShaMark> marks, ShenShaAccumulator acc) {
        if (marks.size() >= 5) {
            acc.adjustLoot(0.05);
        }
    }
}
