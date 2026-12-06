package com.example.yishuaddon.content;

import com.chenchen.yishu.api.DivinationSchool;
import com.chenchen.yishu.api.DivinationVerdict;
import com.chenchen.yishu.calendar.YishuCalendar;
import com.chenchen.yishu.core.YishuRandom;

import java.util.List;

/**
 * 示例门派 —— 掷筊问卦。
 *
 * <p>这是给附属模组开发者看的「最小完整实现」：只要实现 {@link DivinationSchool}
 * 的四个方法（{@link #key()}、{@link #zh()}、{@link #note()}、{@link #read}），
 * 注册进 {@code YishuRegistries.SCHOOL}，就能被 {@code /yishu oracle jiao}
 * 识别，与易枢内置的十二门术数完全平权。
 *
 * <p>掷筊是闽台民间最常见的占法：一对月牙状木筊往地上一掷，一正一反为「圣杯」
 * （吉）、两面皆正为「笑杯」（再掷）、两面皆反为「怒杯」（凶）。这里把掷筊抽象成
 * 一个确定性随机过程 —— 同一个种子、同一时刻、同一问者，筊象永远一致。
 */
public final class ExampleSchool implements DivinationSchool {

    public static final ExampleSchool INSTANCE = new ExampleSchool();

    private ExampleSchool() {
    }

    @Override
    public String key() {
        return "jiao";
    }

    @Override
    public String zh() {
        return "掷筊问卦";
    }

    @Override
    public String note() {
        return "圣笑怒三筊 · 庙里问事的快占";
    }

    @Override
    public DivinationVerdict read(long worldSeed, YishuRandom random, String subject,
                                  YishuCalendar.Moment moment) {
        // 三掷定象：0=圣杯、1=笑杯、2=怒杯
        int cup = random.nextInt(3);
        String cupName;
        String advice;
        double blessing;
        switch (cup) {
            case 0 -> {
                cupName = "圣杯";
                advice = "§a一正一反，神明允了 —— 此事可放手去做。";
                blessing = 0.6D;
            }
            case 1 -> {
                cupName = "笑杯";
                advice = "§e两片皆正，神明笑而不答 —— 再问一次，或改日再来。";
                blessing = 0.0D;
            }
            default -> {
                cupName = "怒杯";
                advice = "§c两片皆反，神明不悦 —— 此事宜缓，先别硬闯。";
                blessing = -0.4D;
            }
        }

        return DivinationVerdict.of(
                this,
                "掷筊问卦 · " + subject,
                List.of(
                        "值日 " + moment.mansionText() + "，节气 " + moment.solarTermText() + "。",
                        "三掷得 §b" + cupName + "§f：" + advice,
                        "§7问者 " + subject + "，同种子同刻同问，筊象可复现。"),
                blessing);
    }
}
