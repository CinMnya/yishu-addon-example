package com.example.yishuaddon.content;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;

import com.example.yishuaddon.YishuAddonExample;

/**
 * 示例内容注册 —— 自定义方块 + 纯物品。
 *
 * <p>演示附属 mod 如何注册原版 {@link BuiltInRegistries#BLOCK} / {@link BuiltInRegistries#ITEM}，
 * 以及如何把自己的内容塞进创造模式物品栏。这是除「易枢自定义注册表（门派/神煞）」之外，
 * 最常用的一类扩展：加自己的方块和物品。
 *
 * <p>26.2 关键约定（照抄 1.21.x 模板会崩）：
 * <ul>
 *   <li>{@link BlockBehaviour.Properties} / {@link Item.Properties} 都必须
 *       {@code setId(ResourceKey)}，否则启动即崩；</li>
 *   <li>注册用原版 {@link Registry#register(Registry, Identifier, Object)}；</li>
 *   <li>方块要有 {@link BlockItem} 才拿得到手上（否则只能指令放置）。</li>
 * </ul>
 */
public final class ExampleBlocks {

    private ExampleBlocks() {
    }

    // ==================================================================== 方块

    /** 聚灵玉：一块会微微发光的装饰玉，贴合易枢的风水主题。 */
    public static final Block SPIRIT_JADE = registerBlock("spirit_jade",
            Block::new,
            BlockBehaviour.Properties.of()
                    .setId(blockKey("spirit_jade"))
                    .mapColor(MapColor.COLOR_LIGHT_GREEN)
                    .strength(2.0F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.GLASS)
                    .lightLevel(state -> 15));

    // ==================================================================== 物品

    /** 占卜铜钱：一枚可用于起卦的示例物品（无对应方块，演示纯物品注册）。 */
    public static final Item DIVINATION_COIN = registerItem("divination_coin",
            new Item(new Item.Properties()
                    .setId(itemKey("divination_coin"))
                    .stacksTo(64)));

    // ==================================================================== 创造物品栏

    public static final ResourceKey<CreativeModeTab> TAB_KEY =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, YishuAddonExample.id("main"));

    public static final CreativeModeTab TAB = Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            YishuAddonExample.id("main"),
            FabricCreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.yishuaddon.main"))
                    .icon(() -> new ItemStack(SPIRIT_JADE))
                    .displayItems((parameters, output) -> {
                        output.accept(SPIRIT_JADE);
                        output.accept(DIVINATION_COIN);
                    })
                    .build());

    // ==================================================================== 工具方法

    private static ResourceKey<Block> blockKey(String path) {
        return ResourceKey.create(Registries.BLOCK, YishuAddonExample.id(path));
    }

    private static ResourceKey<Item> itemKey(String path) {
        return ResourceKey.create(Registries.ITEM, YishuAddonExample.id(path));
    }

    private static Block registerBlock(String name,
                                       java.util.function.Function<BlockBehaviour.Properties, Block> factory,
                                       BlockBehaviour.Properties properties) {
        Block block = factory.apply(properties);
        Registry.register(BuiltInRegistries.BLOCK, YishuAddonExample.id(name), block);
        // 方块的三件套之一：BlockItem，让方块能拿在手里、放进背包
        Registry.register(BuiltInRegistries.ITEM, YishuAddonExample.id(name),
                new BlockItem(block, new Item.Properties()
                        .setId(itemKey(name))
                        .useBlockDescriptionPrefix()));
        return block;
    }

    private static Item registerItem(String name, Item item) {
        return Registry.register(BuiltInRegistries.ITEM, YishuAddonExample.id(name), item);
    }

    /** 触发类加载（静态字段初始化即完成注册）。 */
    public static void init() {
    }
}
