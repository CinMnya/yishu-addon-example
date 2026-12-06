package com.example.yishuaddon.content;

import com.chenchen.yishu.api.ShenShaAccumulator;
import com.chenchen.yishu.api.ShenShaMark;
import com.chenchen.yishu.fate.Bazi;
import com.chenchen.yishu.fate.GanZhi.Zhi;

/**
 * 示例神煞 —— 红鸾星。
 *
 * <p>给附属模组开发者看的「最小完整神煞」：实现 {@link ShenShaMark} 的
 * {@link #key()} / {@link #name()} / {@link #auspice()} / {@link #note()}，
 * 再覆写 {@link #matches}（命中判定）与 {@link #contribute}（效果贡献），
 * 注册进 {@code YishuRegistries.SHENSHA} 即接入命盘生成、命书导出与命盘界面。
 *
 * <p>红鸾主婚喜、人缘。这里用一条极简的查表规则做演示：年支落在「卯午酉子」
 * 四桃花位之一即命中（真实术数规则更复杂，此处在说明接口用法，不追求精确）。
 * 命中后往累加器里写一条「贸易让利 +5%」的效果。
 */
public final class ExampleShenSha implements ShenShaMark {

    public static final ExampleShenSha INSTANCE = new ExampleShenSha();

    private ExampleShenSha() {
    }

    @Override
    public String key() {
        return "hongluan";
    }

    @Override
    public String name() {
        return "红鸾星";
    }

    @Override
    public int auspice() {
        return 1;   // 吉
    }

    @Override
    public String note() {
        return "主婚喜人缘，交易更愿让利";
    }

    @Override
    public boolean matches(Bazi bazi) {
        Zhi yearBranch = bazi.year().zhi();
        return yearBranch == Zhi.MAO || yearBranch == Zhi.WU
                || yearBranch == Zhi.YOU || yearBranch == Zhi.ZI;
    }

    @Override
    public void contribute(ShenShaAccumulator acc) {
        acc.adjustTrade(-0.05);   // 人缘好，交易让利 5%
    }
}
